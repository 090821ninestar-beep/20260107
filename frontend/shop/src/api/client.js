import axios from 'axios';

const client = axios.create({
  baseURL: '/api',
  withCredentials: true // 세션 쿠키 포함 (호환성 유지)
});

// 요청 인터셉터 추가: 모든 요청에 X-Auth-Token 헤더 포함
client.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers['X-Auth-Token'] = token;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default client;
