/**
 * Pages - Admin Appointments Review
 * Task 4.4: Admin interface for managing appointments
 */

Page({
  data: {
    appointments: [],
    page: 1,
    limit: 20,
    total: 0,
    loading: false,
    loadingMore: false,
    noMore: false,
    statusFilter: 'all',
    dateFrom: '',
    dateTo: '',
    stats: {
      total: 0,
      pending: 0,
      confirmed: 0,
      completed: 0,
      cancelled: 0,
    },
  },

  /**
   * Lifecycle: Page load
   */
  onLoad() {
    if (!this.checkAdminAccess()) {
      return;
    }

    this.loadStats();
    this.loadAppointments(true);
  },

  /**
   * Check admin access
   */
  checkAdminAccess() {
    const userStr = wx.getStorageSync('auth_user');
    if (!userStr) {
      wx.navigateTo({ url: '/pages/login/index' });
      return false;
    }

    const user = JSON.parse(userStr);
    if (user.role !== 'admin') {
      wx.showToast({
        title: 'Admin access required',
        icon: 'error',
      });
      return false;
    }

    return true;
  },

  /**
   * Load appointment statistics
   */
  async loadStats() {
    try {
      const response = await api.admin.appointment.stats();
      if (response.code === 200) {
        this.setData({ stats: response.data });
      }
    } catch (error) {
      console.error('Failed to load stats:', error);
    }
  },

  /**
   * Load appointments
   */
  async loadAppointments(reset = false) {
    if (reset) {
      this.setData({ page: 1, appointments: [], loading: true });
    } else {
      this.setData({ loadingMore: true });
    }

    try {
      const params = { page: this.data.page, limit: this.data.limit };

      if (this.data.statusFilter !== 'all') {
        params.status = this.data.statusFilter;
      }
      if (this.data.dateFrom) {
        params.date_from = this.data.dateFrom;
      }
      if (this.data.dateTo) {
        params.date_to = this.data.dateTo;
      }

      const response = await api.admin.appointment.list(params);

      if (response.code === 200) {
        const { appointments, total, page } = response.data;

        if (reset) {
          this.setData({
            appointments,
            total,
            page,
            empty: appointments.length === 0,
          });
        } else {
          this.setData({
            appointments: [...this.data.appointments, ...appointments],
            total,
            page,
          });
        }

        this.setData({ noMore: appointments.length < this.data.limit });
      }
    } catch (error) {
      wx.showToast({
        title: 'Failed to load appointments',
        icon: 'error',
      });
    } finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  /**
   * Handle status filter change
   */
  onStatusChange(e) {
    const statusFilter = e.currentTarget.dataset.status;
    this.setData({ statusFilter });
    this.loadAppointments(true);
  },

  /**
   * Handle date range change
   */
  onDateRangeChange(e) {
    const { type } = e.currentTarget.dataset;
    const date = e.detail.value;

    if (type === 'from') {
      this.setData({ dateFrom: date });
    } else {
      this.setData({ dateTo: date });
    }
  },

  /**
   * Apply filters
   */
  onApplyFilter() {
    this.loadAppointments(true);
  },

  /**
   * Confirm appointment
   */
  async onConfirmTap(e) {
    const appointmentId = this.data.appointments[e.currentTarget.dataset.index].id;

    try {
      const response = await api.admin.appointment.confirm(appointmentId);
      if (response.code === 200) {
        wx.showToast({ title: 'Confirmed', icon: 'success' });
        this.loadAppointments(true);
        this.loadStats();
      }
    } catch (error) {
      wx.showToast({ title: 'Failed', icon: 'error' });
    }
  },

  /**
   * Complete appointment
   */
  async onCompleteTap(e) {
    const appointmentId = this.data.appointments[e.currentTarget.dataset.index].id;

    try {
      const response = await api.admin.appointment.complete(appointmentId);
      if (response.code === 200) {
        wx.showToast({ title: 'Completed', icon: 'success' });
        this.loadAppointments(true);
        this.loadStats();
      }
    } catch (error) {
      wx.showToast({ title: 'Failed', icon: 'error' });
    }
  },

  /**
   * Cancel appointment
   */
  async onCancelTap(e) {
    const appointmentId = this.data.appointments[e.currentTarget.dataset.index].id;

    wx.showModal({
      title: 'Cancel Appointment',
      content: 'Confirm cancellation?',
      success: async (res) => {
        if (res.confirm) {
          try {
            const response = await api.admin.appointment.cancel(appointmentId, {
              reason: 'Cancelled by admin',
            });
            if (response.code === 200) {
              wx.showToast({ title: 'Cancelled', icon: 'success' });
              this.loadAppointments(true);
              this.loadStats();
            }
          } catch (error) {
            wx.showToast({ title: 'Failed', icon: 'error' });
          }
        }
      },
    });
  },

  /**
   * Handle reach bottom
   */
  onReachBottom() {
    if (!this.data.noMore && !this.data.loadingMore) {
      this.setData({ page: this.data.page + 1 });
      this.loadAppointments(false);
    }
  },

  /**
   * Get status color class
   */
  getStatusClass(status) {
    return {
      pending: 'status-pending',
      confirmed: 'status-confirmed',
      completed: 'status-completed',
      cancelled: 'status-cancelled',
    }[status] || '';
  },

  /**
   * TODO: Implement WXML structure
   * - Statistics cards showing:
   *   - Total appointments
   *   - Pending count
   *   - Confirmed count
   *   - Completed count
   *   - Cancelled count
   * - Filter panel:
   *   - Status tabs (all, pending, confirmed, completed, cancelled)
   *   - Date range picker (from/to)
   *   - Apply button
   * - Appointment list with:
   *   - Service name
   *   - User mobile/nickname
   *   - Appointment date/time
   *   - Current status
   *   - Action buttons:
   *     - Confirm (if pending)
   *     - Complete (if confirmed)
   *     - Cancel (always available)
   */
});
