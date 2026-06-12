/**
 * @fileoverview 类型安全的 EventTarget
 * @see https://github.com/DerZade/typescript-event-target/blob/391fc2d6bd750f04eee8b3aa89fe69409b7533d4/src/TypedEventTarget.ts
 */

/**
 * 从 CustomEvent 中提取 detail 类型的工具类型
 */
export type GetDetail<E> = E extends CustomEvent<infer D> ? D : never

/**
 * 可以传递给 {@link TypedEventTarget.addEventListener} 和
 * {@link TypedEventTarget.removeEventListener} 的 `listener` 参数的函数。
 *
 * @template M 事件类型到其对应事件类的映射
 * @template T 要监听的事件类型（必须是 `M` 的键名）
 */
export type TypedEventListener<M, T extends keyof M> = (evt: M[T]) => void | Promise<void>

/**
 * 可以传递给 {@link TypedEventTarget.addEventListener} 和
 * {@link TypedEventTarget.removeEventListener} 的 `listener` 参数的对象。
 *
 * @template M 事件类型到其对应事件类的映射
 * @template T 要监听的事件类型（必须是 `M` 的键名）
 */
export interface TypedEventListenerObject<M, T extends keyof M> {
  handleEvent: (evt: M[T]) => void | Promise<void>
}

/**
 * {@link TypedEventTarget.addEventListener} 和
 * {@link TypedEventTarget.removeEventListener} 中 `listener` 参数的类型。
 *
 * 接收通知的对象（实现了 Event 接口的对象），当指定类型的事件发生时。
 *
 * 可以是一个带有 handleEvent() 方法的对象，也可以是一个 JavaScript 函数。
 *
 * @template M 事件类型到其对应事件类的映射
 * @template T 要监听的事件类型（必须是 `M` 的键名）
 */
export type TypedEventListenerOrEventListenerObject<M, T extends keyof M> =
  | TypedEventListener<M, T>
  | TypedEventListenerObject<M, T>

/**
 * 辅助类型：确保映射中的所有值都是 Event 的子类型
 */
type ValueIsEvent<T> = {
  [key in keyof T]: Event
}

/**
 * 对 EventTarget 的 TypeScript 友好版本
 *
 * @template M 事件类型到其对应事件类的映射
 *
 * @example
 * ```typescript
 * interface MyEventMap {
 *     hello: Event;
 *     time: CustomEvent<number>;
 * }
 *
 * const eventTarget = new TypedEventTarget<MyEventMap>();
 *
 * eventTarget.addEventListener('time', (event) => {
 *     // event 的类型是 CustomEvent<number>
 * });
 * ```
 */
export class TypedEventTarget<M extends ValueIsEvent<M>> extends EventTarget {
  /**
   * 添加事件监听器，用于监听 type 属性值为指定类型的事件。
   * callback 参数设置了事件派发时将被调用的回调函数。
   *
   * options 参数设置监听器特定的选项。为了兼容性，这可以是一个布尔值，
   * 此时该方法的行为与将该值指定为 options 的 capture 参数完全相同。
   *
   * 当设置为 true 时，options 的 capture 阻止 callback 在事件的 eventPhase
   * 属性值为 BUBBLING_PHASE 时被调用。当为 false（或不存在）时，callback
   * 不会在事件的 eventPhase 属性值为 CAPTURING_PHASE 时被调用。无论哪种情况，
   * 如果事件的 eventPhase 属性值为 AT_TARGET，callback 都会被调用。
   *
   * 当设置为 true 时，options 的 passive 表示 callback 不会通过调用 preventDefault()
   * 来取消事件。这用于启用 § 2.8 观察事件监听器中描述的性能优化。
   *
   * 当设置为 true 时，options 的 once 表示 callback 只会被调用一次，
   * 之后事件监听器将被移除。
   *
   * 事件监听器被添加到 target 的事件监听器列表中，如果存在相同的 type、callback 和 capture，
   * 则不会被添加。
   */
  override addEventListener<T extends keyof M & string>(
    type: T,
    listener: TypedEventListenerOrEventListenerObject<M, T> | null,
    options?: boolean | AddEventListenerOptions,
  ): void {
    super.addEventListener(type, listener as EventListenerOrEventListenerObject, options)
  }

  /** 移除 target 的事件监听器列表中具有相同 type、callback 和 options 的事件监听器。 */
  override removeEventListener<T extends keyof M & string>(
    type: T,
    callback: TypedEventListenerOrEventListenerObject<M, T> | null,
    options?: EventListenerOptions | boolean,
  ): void {
    super.removeEventListener(
      type,
      callback as EventListenerOrEventListenerObject,
      options,
    )
  }

  /**
   * 向 target 派发一个合成事件 event，如果 event 的 cancelable 属性值为 false
   * 或未调用其 preventDefault() 方法则返回 true，否则返回 false。
   * @deprecated 为了确保类型安全，请使用 `dispatchTypedEvent` 代替。
   */
  override dispatchEvent(event: Event): boolean {
    return super.dispatchEvent(event)
  }

  /**
   * 向 target 派发一个合成事件 event，如果 event 的 cancelable 属性值为 false
   * 或未调用其 preventDefault() 方法则返回 true，否则返回 false。
   */
  public dispatchTypedEvent<T extends keyof M>(_type: T, event: M[T]): boolean {
    return super.dispatchEvent(event)
  }

  /**
   * 用于方便派发 CustomEvent 的辅助函数，只能用来派发 CustomEvent。
   * 要派发其他事件如 MouseEvent 请使用 {@link dispatchTypedEvent}
   *
   * @param type 事件类型
   * @param args CustomEvent 的 detail 数据
   */
  public dispatch<T extends keyof M & string>(
    type: T,
    ...args: GetDetail<M[T]> extends undefined
      ? [detail?: GetDetail<M[T]>]
      : [detail: GetDetail<M[T]>]
  ): boolean {
    const init: CustomEventInit = args.length > 0 ? { detail: args[0] } : {}

    const event = new CustomEvent(type, init)

    return this.dispatchTypedEvent(type, event as Event as M[T])
  }
}
