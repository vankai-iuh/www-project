/** Backend sinh kiểu với mọi trường tùy chọn; response luôn có đủ nên bỏ dấu ? theo mọi tầng (kể cả mảng, đối tượng lồng). */
export type Req<T> = T extends (infer U)[] ? Req<U>[] : T extends object ? { [K in keyof T]-?: Req<T[K]> } : T;
