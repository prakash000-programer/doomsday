import * as apiModule from './api.js';

const DEFAULT_API_BASE =
    (typeof import.meta !== 'undefined' && import.meta.env && import.meta.env.VITE_API_BASE_URL) ||
    '/api/v1';

/**
 * Resolves the shared Axios client from ./api when configured by the team lead,
 * or falls back cleanly to Fetch so Member 2 builds without modifying shared api.js.
 */
function getConfiguredClient() {
    const candidate = apiModule?.default || apiModule?.api || null;
    if (
        candidate &&
        typeof candidate.get === 'function' &&
        typeof candidate.post === 'function' &&
        typeof candidate.put === 'function' &&
        typeof candidate.delete === 'function'
    ) {
        return candidate;
    }
    return null;
}

function normalizeBaseUrl(base) {
    return base.endsWith('/') ? base.slice(0, -1) : base;
}

function buildUrl(path, params) {
    const base = normalizeBaseUrl(DEFAULT_API_BASE);
    const fullPath = path.startsWith('/api/v1') && base.endsWith('/api/v1')
        ? `${base}${path.slice('/api/v1'.length)}`
        : `${base}${path}`;

    if (!params) {
        return fullPath;
    }

    const search = new URLSearchParams();
    Object.entries(params).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            search.append(key, String(value));
        }
    });
    const queryString = search.toString();
    return queryString ? `${fullPath}?${queryString}` : fullPath;
}

function getAuthToken() {
    if (typeof window === 'undefined' || !window.localStorage) {
        return null;
    }
    return (
        window.localStorage.getItem('token') ||
        window.localStorage.getItem('accessToken') ||
        window.localStorage.getItem('authToken')
    );
}

function normalizeApiError(error, fallbackMessage) {
    const responseData = error?.response?.data || error?.data || null;
    const status = error?.response?.status || error?.status || responseData?.status || 0;
    const fieldErrors = responseData?.fieldErrors || null;
    const message =
        responseData?.message ||
        error?.message ||
        fallbackMessage ||
        'Request failed.';

    const normalized = new Error(message);
    normalized.status = status;
    normalized.fieldErrors = fieldErrors;
    normalized.data = responseData;
    return normalized;
}

async function request(method, path, { body, params } = {}) {
    const client = getConfiguredClient();
    const cleanPath = path.startsWith('/') ? path : `/${path}`;

    if (client) {
        try {
            const clientBase = client.defaults?.baseURL || '';
            const endpointPath =
                clientBase.includes('/api/v1') || cleanPath.startsWith('/api/v1')
                    ? cleanPath
                    : `/api/v1${cleanPath}`;

            let response;
            if (method === 'GET') {
                response = await client.get(endpointPath, { params });
            } else if (method === 'POST') {
                response = await client.post(endpointPath, body, { params });
            } else if (method === 'PUT') {
                response = await client.put(endpointPath, body, { params });
            } else if (method === 'DELETE') {
                response = await client.delete(endpointPath, { params });
            }
            return unwrapResponse(response?.data);
        } catch (error) {
            throw normalizeApiError(error);
        }
    }

    const headers = {
        Accept: 'application/json',
    };
    if (body !== undefined) {
        headers['Content-Type'] = 'application/json';
    }
    const token = getAuthToken();
    if (token) {
        headers.Authorization = token.startsWith('Bearer ') ? token : `Bearer ${token}`;
    }

    const response = await fetch(buildUrl(cleanPath, params), {
        method,
        headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
    });

    const contentType = response.headers?.get?.('content-type') || '';
    const payload = contentType.includes('application/json')
        ? await response.json().catch(() => null)
        : await response.text().catch(() => null);

    if (!response.ok) {
        throw normalizeApiError(
            { status: response.status, data: payload },
            `Request failed with status ${response.status}`
        );
    }

    return unwrapResponse(payload);
}

export function unwrapResponse(payload) {
    if (payload && typeof payload === 'object' && !Array.isArray(payload) && 'data' in payload) {
        return payload.data;
    }
    return payload;
}

const associateService = {
    createProfile(profileData) {
        return request('POST', '/associates', { body: profileData });
    },

    getAllProfiles() {
        return request('GET', '/associates');
    },

    getProfileById(associateId) {
        return request('GET', `/associates/${associateId}`);
    },

    getProfileByUserId(userId) {
        return request('GET', `/associates/by-user/${userId}`);
    },

    updateProfile(associateId, profileData) {
        return request('PUT', `/associates/${associateId}`, { body: profileData });
    },

    selectClientAccount(associateId, accountId) {
        return request('PUT', `/associates/${associateId}/account`, {
            body: { accountId: accountId ?? null },
        });
    },

    deleteProfile(associateId) {
        return request('DELETE', `/associates/${associateId}`);
    },

    getSkills(associateId) {
        return request('GET', `/associates/${associateId}/skills`);
    },

    addSkill(associateId, skillData) {
        return request('POST', `/associates/${associateId}/skills`, { body: skillData });
    },

    updateSkill(associateId, skillId, skillData) {
        return request('PUT', `/associates/${associateId}/skills/${skillId}`, {
            body: skillData,
        });
    },

    removeSkill(associateId, skillId) {
        return request('DELETE', `/associates/${associateId}/skills/${skillId}`);
    },

    getSkillAnalysis(associateId, accountId) {
        return request('GET', `/associates/${associateId}/skill-analysis`, {
            params: accountId ? { accountId } : undefined,
        });
    },

    /**
     * Reads available client accounts from Member 1's endpoint (/api/v1/accounts)
     * when merged and active.
     */
    getAvailableAccounts() {
        return request('GET', '/accounts');
    },
};

export default associateService;
