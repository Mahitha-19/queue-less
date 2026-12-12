import api from './axios';

export const clinicApi = {
  search: (q) => api.get('/clinics', { params: { search: q || undefined } }),
};

export const patientApi = {
  requestOtp: (phone) => api.post('/patients/request-otp', { phone }),
  verifyOtp: (phone, otp) => api.post('/patients/verify-otp', { phone, otp }),
  createProfile: (phone, body) => api.post('/patients/profile', body, { params: { phone } }),
  myQueue: () => api.get('/patients/queue/my'),
};

export const tokenApi = {
  book: (clinicId) => api.post('/tokens/book', { clinicId }),
  my: () => api.get('/tokens/my'),
  cancel: (id) => api.delete(`/tokens/${id}`),
};

export const ownerApi = {
  login: (email, password) => api.post('/owners/login', { email, password }),
  register: (body) => api.post('/register', body),
  queue: (clinicId) => api.get(`/owner/queue/${clinicId}`),
  current: (clinicId) => api.get(`/owner/queue/${clinicId}/current`),
  next: (clinicId) => api.put(`/owner/queue/${clinicId}/next`),
  complete: (clinicId) => api.put(`/owner/queue/${clinicId}/complete`),
};