import c from './client';

const d = (p) => p.then((r) => r.data);

export const authApi = {
  login: (b) => d(c.post('/auth/login', b)),
  register: (b) => d(c.post('/auth/register', b)),
};
export const userApi = {
  me: () => d(c.get('/users/me')),
  update: (b) => d(c.put('/users/me', b)),
  password: (b) => d(c.put('/users/me/password', b)),
  notifications: () => d(c.get('/notifications')),
  readAll: () => d(c.put('/notifications/read-all')),
};
export const movieApi = {
  list: (status) => d(c.get('/movies', { params: { status } })),
  get: (id) => d(c.get(`/movies/${id}`)),
  search: (params) => d(c.get('/movies/search', { params })),
  smart: (q) => d(c.get('/movies/smart-search', { params: { q } })),
  trending: () => d(c.get('/movies/trending')),
  similar: (id) => d(c.get(`/movies/${id}/similar`)),
  reviews: (id) => d(c.get(`/movies/${id}/reviews`)),
  addReview: (id, b) => d(c.post(`/movies/${id}/reviews`, b)),
  recommended: () => d(c.get('/recommendations')),
};
export const theatreApi = {
  cities: () => d(c.get('/theatres/cities')),
  list: () => d(c.get('/theatres')),
};
export const showApi = {
  search: (params) => d(c.get('/shows', { params })),
  get: (id) => d(c.get(`/shows/${id}`)),
  seats: (id) => d(c.get(`/shows/${id}/seats`)),
};
export const bookingApi = {
  create: (b) => d(c.post('/bookings', b)),
  mine: () => d(c.get('/bookings/my')),
  get: (id) => d(c.get(`/bookings/${id}`)),
  cancel: (id) => d(c.put(`/bookings/${id}/cancel`)),
  pay: (b) => d(c.post('/payments/pay', b)),
};
export const couponApi = {
  list: () => d(c.get('/coupons')),
  validate: (code, amount) => d(c.post('/coupons/validate', { code, amount })),
};
export const wishlistApi = {
  list: () => d(c.get('/wishlist')),
  add: (id) => d(c.post(`/wishlist/${id}`)),
  remove: (id) => d(c.delete(`/wishlist/${id}`)),
};
export const adminApi = {
  stats: () => d(c.get('/admin/stats')),
  users: () => d(c.get('/admin/users')),
  bookings: () => d(c.get('/admin/bookings')),
  addMovie: (b) => d(c.post('/admin/movies', b)),
  updateMovie: (id, b) => d(c.put(`/admin/movies/${id}`, b)),
  deleteMovie: (id) => d(c.delete(`/admin/movies/${id}`)),
  theatres: () => d(c.get('/theatres')),
  addTheatre: (b) => d(c.post('/admin/theatres', b)),
  updateTheatre: (id, b) => d(c.put(`/admin/theatres/${id}`, b)),
  deleteTheatre: (id) => d(c.delete(`/admin/theatres/${id}`)),
  screens: () => d(c.get('/admin/screens')),
  addScreen: (b) => d(c.post('/admin/screens', b)),
  deleteScreen: (id) => d(c.delete(`/admin/screens/${id}`)),
  shows: () => d(c.get('/admin/shows')),
  addShow: (b) => d(c.post('/admin/shows', b)),
  deleteShow: (id) => d(c.delete(`/admin/shows/${id}`)),
  coupons: () => d(c.get('/admin/coupons')),
  addCoupon: (b) => d(c.post('/admin/coupons', b)),
  updateCoupon: (id, b) => d(c.put(`/admin/coupons/${id}`, b)),
  deleteCoupon: (id) => d(c.delete(`/admin/coupons/${id}`)),
};
