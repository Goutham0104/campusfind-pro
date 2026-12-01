// API Client for CampusFind Pro

const BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

function getAuthHeader() {
  const token = localStorage.getItem('token');
  return token ? { Authorization: `Bearer ${token}` } : {};
}

export const api = {
  async openClaimEvidence(claimId) {
    const res = await fetch(`${BASE_URL}/api/claims/${claimId}/evidence`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) {
      throw new Error('Failed to load claim evidence');
    }
    const blob = await res.blob();
    const url = URL.createObjectURL(blob);
    window.open(url, '_blank', 'noopener,noreferrer');
  },

  // Auth
  async login(username, password) {
    const res = await fetch(`${BASE_URL}/api/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Login failed' }));
      throw new Error(err.message || 'Login failed');
    }
    return res.json();
  },

  async register(data) {
    const res = await fetch(`${BASE_URL}/api/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Registration failed' }));
      throw new Error(err.message || 'Registration failed');
    }
    return res.json();
  },

  // Items
  async getItems(params = {}) {
    const query = new URLSearchParams();
    if (params.type) query.append('type', params.type);
    if (params.category) query.append('category', params.category);
    if (params.status) query.append('status', params.status);
    if (params.query) query.append('query', params.query);
    if (params.page !== undefined) query.append('page', params.page);
    if (params.size !== undefined) query.append('size', params.size);
    if (params.sortBy) query.append('sortBy', params.sortBy);
    if (params.direction) query.append('direction', params.direction);

    const res = await fetch(`${BASE_URL}/api/items?${query.toString()}`);
    if (!res.ok) throw new Error('Failed to fetch items');
    return res.json();
  },

  async getItemById(id) {
    const res = await fetch(`${BASE_URL}/api/items/${id}`);
    if (!res.ok) throw new Error('Failed to fetch item details');
    return res.json();
  },

  async getMatchesForItem(id) {
    const res = await fetch(`${BASE_URL}/api/items/${id}/matches`);
    if (!res.ok) throw new Error('Failed to fetch item matches');
    return res.json();
  },

  async getMyItems() {
    const res = await fetch(`${BASE_URL}/api/items/my-items`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to fetch your items');
    return res.json();
  },

  async createItem(formData) {
    const res = await fetch(`${BASE_URL}/api/items`, {
      method: 'POST',
      headers: { ...getAuthHeader() },
      body: formData
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to create item' }));
      throw new Error(err.message || 'Failed to create item');
    }
    return res.json();
  },

  async updateItem(id, formData) {
    const res = await fetch(`${BASE_URL}/api/items/${id}`, {
      method: 'PUT',
      headers: { ...getAuthHeader() },
      body: formData
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to update item' }));
      throw new Error(err.message || 'Failed to update item');
    }
    return res.json();
  },

  async receiveItem(id, receiveData) {
    const res = await fetch(`${BASE_URL}/api/items/${id}/receive`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader()
      },
      body: JSON.stringify(receiveData)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to record intake' }));
      throw new Error(err.message || 'Failed to record intake');
    }
    return res.json();
  },

  async deleteItem(id) {
    const res = await fetch(`${BASE_URL}/api/items/${id}`, {
      method: 'DELETE',
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to delete item' }));
      throw new Error(err.message || 'Failed to delete item');
    }
    return res.json();
  },

  // Claims
  async createClaim(formData) {
    const res = await fetch(`${BASE_URL}/api/claims`, {
      method: 'POST',
      headers: { ...getAuthHeader() },
      body: formData
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to submit claim' }));
      throw new Error(err.message || 'Failed to submit claim');
    }
    return res.json();
  },

  async getMyClaims() {
    const res = await fetch(`${BASE_URL}/api/claims/my-claims`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to fetch claims');
    return res.json();
  },

  async getClaimsForItem(itemId) {
    const res = await fetch(`${BASE_URL}/api/claims/item/${itemId}`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to fetch claims for item');
    return res.json();
  },

  async reviewClaim(claimId, status, reviewNotes) {
    const res = await fetch(`${BASE_URL}/api/claims/${claimId}/review`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader()
      },
      body: JSON.stringify({ status, reviewNotes })
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to review claim' }));
      throw new Error(err.message || 'Failed to review claim');
    }
    return res.json();
  },

  async confirmHandover(claimId, handoverData) {
    const payload = typeof handoverData === 'string'
      ? { handoverNotes: handoverData, verifiedIdentity: true, collectionAcknowledgment: 'Claimant signed acknowledgment receipt' }
      : handoverData;
    const res = await fetch(`${BASE_URL}/api/claims/${claimId}/handover`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader()
      },
      body: JSON.stringify(payload)
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: 'Failed to confirm handover' }));
      throw new Error(err.message || 'Failed to confirm handover');
    }
    return res.json();
  },

  // Notifications
  async getNotifications() {
    const res = await fetch(`${BASE_URL}/api/notifications`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) return [];
    return res.json();
  },

  async getUnreadNotificationCount() {
    const res = await fetch(`${BASE_URL}/api/notifications/unread-count`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) return { unreadCount: 0 };
    return res.json();
  },

  async markNotificationRead(id) {
    const res = await fetch(`${BASE_URL}/api/notifications/${id}/read`, {
      method: 'PUT',
      headers: { ...getAuthHeader() }
    });
    return res.json();
  },

  async markAllNotificationsRead() {
    const res = await fetch(`${BASE_URL}/api/notifications/read-all`, {
      method: 'PUT',
      headers: { ...getAuthHeader() }
    });
    return res.json();
  },

  // Admin
  async getAdminStats() {
    const res = await fetch(`${BASE_URL}/api/admin/stats`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to load admin stats');
    return res.json();
  },

  async getAdminUsers() {
    const res = await fetch(`${BASE_URL}/api/admin/users`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to load user list');
    return res.json();
  },

  async toggleUserStatus(userId) {
    const res = await fetch(`${BASE_URL}/api/admin/users/${userId}/toggle-status`, {
      method: 'PATCH',
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to update user status');
    return res.json();
  },

  async changeUserRole(userId, role) {
    const res = await fetch(`${BASE_URL}/api/admin/users/${userId}/role`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader()
      },
      body: JSON.stringify({ role })
    });
    if (!res.ok) throw new Error('Failed to update user role');
    return res.json();
  },

  async getAdminClaims() {
    const res = await fetch(`${BASE_URL}/api/admin/claims`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to load all claims');
    return res.json();
  },

  // User profile
  async getProfile() {
    const res = await fetch(`${BASE_URL}/api/users/profile`, {
      headers: { ...getAuthHeader() }
    });
    if (!res.ok) throw new Error('Failed to fetch profile');
    return res.json();
  },

  async updateProfile(data) {
    const res = await fetch(`${BASE_URL}/api/users/profile`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...getAuthHeader()
      },
      body: JSON.stringify(data)
    });
    if (!res.ok) throw new Error('Failed to update profile');
    return res.json();
  }
};
