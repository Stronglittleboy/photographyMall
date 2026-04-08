/**
 * Pages - My Appointments List
 * Task 4.1: Display user's appointments with status and cancel option
 * Depends on Task 2.7 (Appointment CRUD API)
 */

Page({
  data: {
    appointments: [],
    statusFilter: 'all', // all, pending, confirmed, completed, cancelled
    page: 1,
    limit: 10,
    total: 0,
    loading: false,
    loadingMore: false,
    noMore: false,
    empty: false,
  },

  /**
   * Lifecycle: Page load
   * Check authentication and load user's appointments
   */
  onLoad() {
    // Check login
    if (!wx.getStorageSync('auth_token')) {
      wx.showToast({
        title: 'Please login first',
        icon: 'error',
      });

      setTimeout(() => {
        wx.navigateTo({ url: '/pages/login/index' });
      }, 1500);
      return;
    }

    this.loadAppointments(true);
  },

  /**
   * Load appointments from API
   * @param {boolean} reset - Reset to page 1 if true
   */
  async loadAppointments(reset = false) {
    if (reset) {
      this.setData({ page: 1, appointments: [], loading: true });
    } else {
      this.setData({ loadingMore: true });
    }

    try {
      const { statusFilter, page, limit } = this.data;
      const params = { page, limit };

      if (statusFilter !== 'all') {
        params.status = statusFilter;
      }

      const response = await api.appointment.list(params);

      if (response.code === 200) {
        const { appointments, total, page: currentPage } = response.data;

        if (reset) {
          this.setData({
            appointments,
            total,
            page: currentPage,
            empty: appointments.length === 0,
            noMore: appointments.length < limit,
          });
        } else {
          this.setData({
            appointments: [...this.data.appointments, ...appointments],
            total,
            page: currentPage,
            noMore: appointments.length < limit,
          });
        }
      } else {
        wx.showToast({
          title: response.message || 'Failed to load appointments',
          icon: 'error',
        });
      }
    } catch (error) {
      wx.showToast({
        title: error.message || 'Network error',
        icon: 'error',
      });
    } finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  /**
   * Handle status filter change (via segmented control or tabs)
   */
  onStatusChange(e) {
    const statusFilter = e.currentTarget.dataset.status;
    this.setData({ statusFilter });
    this.loadAppointments(true);
  },

  /**
   * Handle infinite scroll (reach bottom)
   */
  onReachBottom() {
    if (this.data.noMore || this.data.loadingMore) {
      return;
    }

    const { page, limit, total, appointments } = this.data;

    if (appointments.length >= total) {
      this.setData({ noMore: true });
      return;
    }

    this.setData({ page: page + 1 });
    this.loadAppointments(false);
  },

  /**
   * Handle pull-to-refresh
   */
  onPullDownRefresh() {
    this.loadAppointments(true);
    wx.stopPullDownRefresh();
  },

  /**
   * Handle cancel appointment button
   */
  async onCancelTap(e) {
    const appointmentId = e.currentTarget.dataset.id;

    wx.showModal({
      title: 'Cancel Appointment',
      content: 'Are you sure you want to cancel this appointment?',
      confirmText: 'Yes',
      cancelText: 'No',
      success: (res) => {
        if (res.confirm) {
          this.cancelAppointment(appointmentId);
        }
      },
    });
  },

  /**
   * Call API to cancel appointment
   */
  async cancelAppointment(appointmentId) {
    try {
      const response = await api.appointment.cancel(appointmentId, {
        reason: 'User cancelled',
      });

      if (response.code === 200) {
        wx.showToast({
          title: 'Appointment cancelled',
          icon: 'success',
          duration: 1500,
        });

        // Reload appointments
        setTimeout(() => {
          this.loadAppointments(true);
        }, 1500);
      } else {
        wx.showToast({
          title: response.message || 'Failed to cancel',
          icon: 'error',
        });
      }
    } catch (error) {
      wx.showToast({
        title: error.message || 'Network error',
        icon: 'error',
      });
    }
  },

  /**
   * Handle appointment detail tap
   */
  onAppointmentTap(e) {
    const appointmentId = e.currentTarget.dataset.id;
    wx.navigateTo({
      url: `/pages/appointments/detail/index?id=${appointmentId}`,
    });
  },

  /**
   * Get status display text
   */
  getStatusText(status) {
    const statusMap = {
      pending: 'Pending',
      confirmed: 'Confirmed',
      completed: 'Completed',
      cancelled: 'Cancelled',
    };
    return statusMap[status] || status;
  },

  /**
   * Get status badge style
   */
  getStatusClass(status) {
    const classMap = {
      pending: 'status-pending',
      confirmed: 'status-confirmed',
      completed: 'status-completed',
      cancelled: 'status-cancelled',
    };
    return classMap[status] || '';
  },

  /**
   * TODO: Implement WXML structure
   * - Status filter tabs/segmented control (all, pending, confirmed, completed, cancelled)
   * - Appointment list items showing:
   *   - Service name
   *   - Appointment date and time
   *   - Status badge with color coding
   *   - Customer name and phone (if available)
   *   - Cancel button (only for pending appointments)
   * - Empty state message
   * - Loading indicator
   * - Pull-to-refresh support
   */
});
