import axios from "axios";

const customAxios = axios.create({
  baseURL: "http://localhost:8080/api",
});

const publicEndpoints = ["/auth/login", "/auth/register"];

customAxios.interceptors.request.use(
  (config) => {
    const requestUrl = config.url || "";

    const isPublicEndpoint = publicEndpoints.some((endpoint) =>
      requestUrl.includes(endpoint)
    );

    if (!isPublicEndpoint) {
      const token = localStorage.getItem("token");
      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    }

    return config;
  },
  (error) => Promise.reject(error)
);

export default customAxios;