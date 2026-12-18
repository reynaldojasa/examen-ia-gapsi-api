/**
 * Patrón: Adapter.
 * Aísla al resto del Gateway de los detalles de transporte hacia el Service
 * Java (URL base, headers internos, forma del payload). Si el Service cambiara
 * de REST a gRPC, solo esta clase cambia.
 */
const axios = require('axios');
const config = require('../config');

class ServiceClientAdapter {
  constructor(baseUrl = config.serviceBaseUrl) {
    this.http = axios.create({ baseURL: baseUrl, timeout: 5000 });
  }

  async listTasks(userId, { limit, cursor }) {
    return this._request('get', '/internal/tasks', userId, {
      params: { limit, cursor },
    });
  }

  async createTask(userId, { title, description }) {
    return this._request('post', '/internal/tasks', userId, {
      data: { title, description },
    });
  }

  async updateTask(userId, taskId, { title, description, completed }) {
    return this._request('patch', `/internal/tasks/${taskId}`, userId, {
      data: { title, description, completed },
    });
  }

  async deleteTask(userId, taskId) {
    return this._request('delete', `/internal/tasks/${taskId}`, userId, {});
  }

  async _request(method, path, userId, { params, data } = {}) {
    try {
      const response = await this.http.request({
        method,
        url: path,
        params,
        data,
        headers: { 'X-User-Id': userId },
      });
      return response.data;
    } catch (err) {
      const status = err.response?.status || 502;
      const body = err.response?.data || {};
      const serviceError = new Error(body.message || 'Error al comunicarse con el Service');
      serviceError.isServiceError = true;
      serviceError.status = status;
      serviceError.code = body.code || 'SERVICE_UNAVAILABLE';
      throw serviceError;
    }
  }
}

module.exports = ServiceClientAdapter;
