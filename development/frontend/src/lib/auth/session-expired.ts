// Bộ phát sự kiện "hết phiên": client API báo khi làm mới thất bại, AuthProvider nghe để chuyển về trang đăng nhập.
type Listener = () => void;
const listeners = new Set<Listener>();

export function onSessionExpired(listener: Listener) {
  listeners.add(listener);
  return () => {
    listeners.delete(listener);
  };
}

export function emitSessionExpired() {
  listeners.forEach((l) => l());
}
