export interface RGB {
  r: number
  g: number
  b: number
}

export interface ColorScheme {
  [key: string]: RGB
}

export interface CoverColors {
  main?: RGB
  light?: ColorScheme
  dark?: ColorScheme
}
