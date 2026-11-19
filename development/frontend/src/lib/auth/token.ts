// Access token chỉ giữ trong bộ nhớ, không lưu localStorage (ADR-004). Làm mới token: hướng dẫn 0.4.
let accessToken: string | null = null;

export function getAccessToken() {
  return accessToken;
}

export function setAccessToken(token: string | null) {
  accessToken = token;
}
