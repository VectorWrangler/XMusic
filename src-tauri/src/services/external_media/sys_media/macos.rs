use std::{
    ptr::NonNull,
    sync::Mutex,
};

use anyhow::Result;
use block2::RcBlock;
use log::{debug, error, trace};
use objc2::{
    rc::Retained,
    runtime::{AnyObject, ProtocolObject},
};
use objc2_app_kit::NSImage;
use objc2_foundation::{NSArray, NSData, NSMutableDictionary, NSNumber, NSSize, NSString};
use objc2_media_player::{
    MPChangePlaybackPositionCommandEvent, MPChangePlaybackRateCommandEvent,
    MPChangeRepeatModeCommandEvent, MPChangeShuffleModeCommandEvent, MPMediaItemArtwork,
    MPMediaItemPropertyAlbumTitle, MPMediaItemPropertyArtist, MPMediaItemPropertyArtwork,
    MPMediaItemPropertyPersistentID, MPMediaItemPropertyPlaybackDuration, MPMediaItemPropertyTitle,
    MPNowPlayingInfoCenter, MPNowPlayingInfoPropertyElapsedPlaybackTime,
    MPNowPlayingInfoPropertyPlaybackRate, MPNowPlayingPlaybackState, MPRemoteCommand,
    MPRemoteCommandCenter, MPRemoteCommandEvent, MPRemoteCommandHandlerStatus, MPRepeatType,
    MPShuffleType,
};

use crate::services::external_media::model::{
    MetadataPayload, PlayModePayload, PlayStatePayload, PlaybackStatus, SystemMediaEvent,
    SystemMediaEventType, TimelinePayload,
};
use crate::services::external_media::sys_media::{
    SystemMediaControls, SYSTEM_MEDIA_CALLBACK,
};

pub(crate) struct MacosImpl {
    np_info_ctr: Retained<MPNowPlayingInfoCenter>,
    cmd_ctr: Retained<MPRemoteCommandCenter>,
    info: Mutex<Retained<NSMutableDictionary<NSString, AnyObject>>>,
    target_tokens: Mutex<Vec<(Retained<MPRemoteCommand>, Retained<AnyObject>)>>,
}

#[allow(clippy::non_send_fields_in_send_ty)]
unsafe impl Send for MacosImpl {}
unsafe impl Sync for MacosImpl {}

impl MacosImpl {
    pub fn new() -> Self {
        unsafe {
            let np_info_ctr = MPNowPlayingInfoCenter::defaultCenter();
            let cmd_ctr = MPRemoteCommandCenter::sharedCommandCenter();
            let info = NSMutableDictionary::new();

            Self {
                np_info_ctr,
                cmd_ctr,
                info: Mutex::new(info),
                target_tokens: Mutex::new(Vec::new()),
            }
        }
    }

    fn store_token(&self, command: &MPRemoteCommand, token: Retained<AnyObject>) {
        if let Ok(mut tokens) = self.target_tokens.lock() {
            tokens.push((command.retain(), token));
        } else {
            error!("无法锁定 target_tokens，token 可能泄漏");
        }
    }

    fn add_command_handler(&self, command: &MPRemoteCommand, event_type: SystemMediaEventType) {
        let block = RcBlock::new(
            move |_: NonNull<MPRemoteCommandEvent>| -> MPRemoteCommandHandlerStatus {
                debug!("MPRemoteCommand 触发: {:?}", event_type);
                if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                    callback(SystemMediaEvent::new(event_type));
                }
                MPRemoteCommandHandlerStatus::Success
            },
        );

        unsafe {
            command.setEnabled(true);
            let token = command.addTargetWithHandler(&block);
            self.store_token(command, token);
        }
    }

    fn add_toggle_handler(&self) {
        let command = unsafe { self.cmd_ctr.togglePlayPauseCommand() };
        let info_ctr = self.np_info_ctr.clone();

        let block = RcBlock::new(move |_| -> MPRemoteCommandHandlerStatus {
            let current_state = unsafe { info_ctr.playbackState() };

            let event_type = if current_state == MPNowPlayingPlaybackState::Playing {
                SystemMediaEventType::Pause
            } else {
                SystemMediaEventType::Play
            };

            debug!("MPRemoteCommand Toggle 触发: {:?}", event_type);
            if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                callback(SystemMediaEvent::new(event_type));
            }
            MPRemoteCommandHandlerStatus::Success
        });

        unsafe {
            command.setEnabled(true);
            let token = command.addTargetWithHandler(&block);
            self.store_token(&command, token);
        }
    }

    fn add_seek_handler(&self) {
        let command = unsafe { self.cmd_ctr.changePlaybackPositionCommand() };

        let block = RcBlock::new(
            move |event: NonNull<MPRemoteCommandEvent>| -> MPRemoteCommandHandlerStatus {
                let seek_evt_opt = unsafe { Retained::retain(event.as_ptr()) }
                    .and_then(|evt| evt.downcast::<MPChangePlaybackPositionCommandEvent>().ok());

                if let Some(seek_evt) = seek_evt_opt {
                    let position_seconds = unsafe { seek_evt.positionTime() };
                    let position_ms = position_seconds * 1000.0;

                    debug!("MPChangePlaybackPositionCommand 触发: {}ms", position_ms);

                    if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                        callback(SystemMediaEvent::seek(position_ms));
                    }
                }

                MPRemoteCommandHandlerStatus::Success
            },
        );

        unsafe {
            command.setEnabled(true);
            let token = command.addTargetWithHandler(&block);
            self.store_token(&command, token);
        }
    }

    fn add_change_playback_rate_handler(&self) {
        let command = unsafe { self.cmd_ctr.changePlaybackRateCommand() };

        let block = RcBlock::new(
            move |event: NonNull<MPRemoteCommandEvent>| -> MPRemoteCommandHandlerStatus {
                let rate_evt_opt = unsafe { Retained::retain(event.as_ptr()) }
                    .and_then(|evt| evt.downcast::<MPChangePlaybackRateCommandEvent>().ok());

                if let Some(rate_evt) = rate_evt_opt {
                    let rate = unsafe { rate_evt.playbackRate() };
                    debug!("MPChangePlaybackRateCommand 触发: {}", rate);

                    if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                        callback(SystemMediaEvent::set_rate(f64::from(rate)));
                    }
                }

                MPRemoteCommandHandlerStatus::Success
            },
        );

        unsafe {
            command.setEnabled(true);
            let rates = NSArray::from_retained_slice(&[
                NSNumber::new_f64(0.25),
                NSNumber::new_f64(0.5),
                NSNumber::new_f64(0.75),
                NSNumber::new_f64(1.0),
                NSNumber::new_f64(1.25),
                NSNumber::new_f64(1.5),
                NSNumber::new_f64(1.75),
                NSNumber::new_f64(2.0),
            ]);
            command.setSupportedPlaybackRates(&rates);

            let token = command.addTargetWithHandler(&block);
            self.store_token(&command, token);
        }
    }

    fn add_shuffle_handler(&self) {
        let command = unsafe { self.cmd_ctr.changeShuffleModeCommand() };

        let block = RcBlock::new(
            move |event: NonNull<MPRemoteCommandEvent>| -> MPRemoteCommandHandlerStatus {
                let raw_evt = unsafe { Retained::retain(event.as_ptr()) };

                if raw_evt
                    .and_then(|e| e.downcast::<MPChangeShuffleModeCommandEvent>().ok())
                    .is_some()
                {
                    debug!("MPChangeShuffleModeCommand 触发");
                    if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                        callback(SystemMediaEvent::new(SystemMediaEventType::ToggleShuffle));
                    }
                }
                MPRemoteCommandHandlerStatus::Success
            },
        );

        unsafe {
            command.setEnabled(true);
            let token = command.addTargetWithHandler(&block);
            self.store_token(&command, token);
        }
    }

    fn add_repeat_handler(&self) {
        let command = unsafe { self.cmd_ctr.changeRepeatModeCommand() };

        let block = RcBlock::new(
            move |event: NonNull<MPRemoteCommandEvent>| -> MPRemoteCommandHandlerStatus {
                let raw_evt = unsafe { Retained::retain(event.as_ptr()) };

                if raw_evt
                    .and_then(|e| e.downcast::<MPChangeRepeatModeCommandEvent>().ok())
                    .is_some()
                {
                    debug!("MPChangeRepeatModeCommand 触发");
                    if let Some(callback) = SYSTEM_MEDIA_CALLBACK.get() {
                        callback(SystemMediaEvent::new(SystemMediaEventType::ToggleRepeat));
                    }
                }
                MPRemoteCommandHandlerStatus::Success
            },
        );

        unsafe {
            command.setEnabled(true);
            let token = command.addTargetWithHandler(&block);
            self.store_token(&command, token);
        }
    }

    fn setup_event_listeners(&self) {
        unsafe {
            self.add_command_handler(&self.cmd_ctr.playCommand(), SystemMediaEventType::Play);
            self.add_command_handler(&self.cmd_ctr.pauseCommand(), SystemMediaEventType::Pause);
            self.add_toggle_handler();
            self.add_command_handler(
                &self.cmd_ctr.previousTrackCommand(),
                SystemMediaEventType::PreviousSong,
            );
            self.add_command_handler(
                &self.cmd_ctr.nextTrackCommand(),
                SystemMediaEventType::NextSong,
            );
            self.add_command_handler(&self.cmd_ctr.stopCommand(), SystemMediaEventType::Stop);
        }

        self.add_seek_handler();
        self.add_change_playback_rate_handler();
        self.add_shuffle_handler();
        self.add_repeat_handler();
    }

    fn set_commands_enabled(&self, enabled: bool) {
        unsafe {
            self.cmd_ctr.playCommand().setEnabled(enabled);
            self.cmd_ctr.pauseCommand().setEnabled(enabled);
            self.cmd_ctr.togglePlayPauseCommand().setEnabled(enabled);
            self.cmd_ctr.nextTrackCommand().setEnabled(enabled);
            self.cmd_ctr.previousTrackCommand().setEnabled(enabled);
            self.cmd_ctr.stopCommand().setEnabled(enabled);
            self.cmd_ctr
                .changePlaybackPositionCommand()
                .setEnabled(enabled);
            self.cmd_ctr.changePlaybackRateCommand().setEnabled(enabled);
            self.cmd_ctr.changeShuffleModeCommand().setEnabled(enabled);
            self.cmd_ctr.changeRepeatModeCommand().setEnabled(enabled);
        }
    }
}

impl Drop for MacosImpl {
    fn drop(&mut self) {
        let _ = self.shutdown();
    }
}

impl SystemMediaControls for MacosImpl {
    fn initialize(&self) -> Result<()> {
        self.setup_event_listeners();
        Ok(())
    }

    fn enable(&self) -> Result<()> {
        self.set_commands_enabled(true);
        Ok(())
    }

    fn disable(&self) -> Result<()> {
        self.set_commands_enabled(false);
        Ok(())
    }

    fn shutdown(&self) -> Result<()> {
        self.set_commands_enabled(false);

        if let Ok(mut tokens) = self.target_tokens.lock() {
            for (command, token) in tokens.drain(..) {
                unsafe {
                    command.removeTarget(Some(&token));
                }
            }
        } else {
            error!("关闭时无法锁定 target_tokens，handler 可能泄漏");
        }

        unsafe {
            self.np_info_ctr.setNowPlayingInfo(None);
        }

        trace!("销毁了 MacosImpl");
        Ok(())
    }

    fn update_metadata(&self, payload: MetadataPayload) {
        debug!(
            "正在更新 macOS NowPlayingInfo 元数据: title={}, artist={}, album={}, ncm_id={:?}",
            payload.song_name, payload.author_name, payload.album_name, payload.ncm_id
        );

        let info = match self.info.lock() {
            Ok(g) => g,
            Err(e) => {
                error!("macOS update_metadata 锁中毒: {:?}", e);
                return;
            }
        };

        unsafe {
            info.setObject_forKey(
                &NSString::from_str(&payload.song_name),
                ProtocolObject::from_ref(MPMediaItemPropertyTitle),
            );
            info.setObject_forKey(
                &NSString::from_str(&payload.author_name),
                ProtocolObject::from_ref(MPMediaItemPropertyArtist),
            );
            info.setObject_forKey(
                &NSString::from_str(&payload.album_name),
                ProtocolObject::from_ref(MPMediaItemPropertyAlbumTitle),
            );

            info.setObject_forKey(
                &NSNumber::new_f64(0.0),
                ProtocolObject::from_ref(MPNowPlayingInfoPropertyElapsedPlaybackTime),
            );

            let persistent_id = payload.ncm_id.unwrap_or_else(|| {
                std::time::SystemTime::now()
                    .duration_since(std::time::UNIX_EPOCH)
                    .unwrap_or_default()
                    .as_millis() as i64
            });

            info.setObject_forKey(
                &NSNumber::new_i64(persistent_id),
                ProtocolObject::from_ref(MPMediaItemPropertyPersistentID),
            );

            if let Some(duration_ms) = payload.duration {
                let duration_secs = duration_ms / 1000.0;
                info.setObject_forKey(
                    &NSNumber::new_f64(duration_secs),
                    ProtocolObject::from_ref(MPMediaItemPropertyPlaybackDuration),
                );
            } else {
                info.removeObjectForKey(MPMediaItemPropertyPlaybackDuration);
            }

            if let Some(data) = payload.cover_data {
                let ns_data = NSData::from_vec(data);
                let img = NSImage::alloc();

                if let Some(img) = NSImage::initWithData(img, &ns_data) {
                    let img_size = img.size();

                    let handler = RcBlock::new(move |_: NSSize| -> NonNull<NSImage> {
                        let ptr = Retained::as_ptr(&img);
                        NonNull::new(ptr.cast_mut()).expect("NSImage 指针不应为空")
                    });

                    let artwork = MPMediaItemArtwork::alloc();
                    let artwork = MPMediaItemArtwork::initWithBoundsSize_requestHandler(
                        artwork, img_size, &handler,
                    );

                    info.setObject_forKey(
                        &artwork,
                        ProtocolObject::from_ref(MPMediaItemPropertyArtwork),
                    );
                }
            } else {
                info.removeObjectForKey(MPMediaItemPropertyArtwork);
            }

            self.np_info_ctr.setNowPlayingInfo(Some(&*info));
        }
    }

    fn update_playback_status(&self, payload: PlayStatePayload) {
        debug!("正在更新 macOS 播放状态: {:?}", payload.status);
        let macos_state = match payload.status {
            PlaybackStatus::Playing => MPNowPlayingPlaybackState::Playing,
            PlaybackStatus::Paused => MPNowPlayingPlaybackState::Paused,
        };

        unsafe {
            self.np_info_ctr.setPlaybackState(macos_state);
        }
    }

    fn update_playback_rate(&self, rate: f64) {
        if let Ok(mut info_guard) = self.info.lock() {
            let info = &mut *info_guard;
            unsafe {
                info.setObject_forKey(
                    &NSNumber::new_f64(rate),
                    ProtocolObject::from_ref(MPNowPlayingInfoPropertyPlaybackRate),
                );
                self.np_info_ctr.setNowPlayingInfo(Some(info));
            }
        }
    }

    fn update_volume(&self, _volume: f64) {
        // macOS 上不支持音量控制
    }

    fn update_timeline(&self, payload: TimelinePayload) {
        let current_secs = payload.current_time / 1000.0;
        let total_secs = payload.total_time / 1000.0;

        if let Ok(mut info_guard) = self.info.lock() {
            let info = &mut *info_guard;

            unsafe {
                info.setObject_forKey(
                    &NSNumber::new_f64(current_secs),
                    ProtocolObject::from_ref(MPNowPlayingInfoPropertyElapsedPlaybackTime),
                );

                info.setObject_forKey(
                    &NSNumber::new_f64(total_secs),
                    ProtocolObject::from_ref(MPMediaItemPropertyPlaybackDuration),
                );

                self.np_info_ctr.setNowPlayingInfo(Some(info));
            }
        }
    }

    fn update_play_mode(&self, payload: PlayModePayload) {
        debug!(
            "正在更新 macOS 播放模式: is_shuffling={}, repeat_mode={:?}",
            payload.is_shuffling, payload.repeat_mode
        );
        unsafe {
            let shuffle_cmd = self.cmd_ctr.changeShuffleModeCommand();
            let shuffle_type = if payload.is_shuffling {
                MPShuffleType::Items
            } else {
                MPShuffleType::Off
            };
            shuffle_cmd.setCurrentShuffleType(shuffle_type);

            let repeat_cmd = self.cmd_ctr.changeRepeatModeCommand();
            let repeat_type = match payload.repeat_mode {
                crate::services::external_media::model::RepeatMode::None => MPRepeatType::Off,
                crate::services::external_media::model::RepeatMode::Track => MPRepeatType::One,
                crate::services::external_media::model::RepeatMode::List => MPRepeatType::All,
            };
            repeat_cmd.setCurrentRepeatType(repeat_type);
        }
    }
}
