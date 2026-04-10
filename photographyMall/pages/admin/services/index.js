/**
 * Pages - Admin Services Management
 * Task 4.4: Admin interface for service CRUD operations
 */

Page({
  data: {
    services: [],
    page: 1,
    limit: 20,
    total: 0,
    loading: false,
    loadingMore: false,
    noMore: false,
    categoryId: null,
    showForm: false,
    formData: {
      id: null,
      name: '',
      description: '',
      price: '',
      category_id: '',
      status: 'offline',
      sort_order: 0,
      images: [],
    },
    categories: [],
  },

  /**
   * Lifecycle: Page load
   * Check admin access and load services
   */
  onLoad() {
    // Check admin permission
    if (!this.checkAdminAccess()) {
      return;
    }

    this.loadCategories();
    this.loadServices(true);
  },

  /**
   * Check if current user is admin
   */
  checkAdminAccess() {
    const userStr = wx.getStorageSync('auth_user');
    if (!userStr) {
      wx.showToast({
        title: 'Please login',
        icon: 'error',
      });
      setTimeout(() => {
        wx.navigateTo({ url: '/pages/login/index' });
      }, 1500);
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
   * Load categories for dropdown
   */
  async loadCategories() {
    try {
      const response = await api.category.list();
      if (response.code === 200) {
        this.setData({ categories: response.data.categories || [] });
      }
    } catch (error) {
      console.error('Failed to load categories:', error);
    }
  },

  /**
   * Load services from admin API
   */
  async loadServices(reset = false) {
    if (reset) {
      this.setData({ page: 1, services: [], loading: true });
    } else {
      this.setData({ loadingMore: true });
    }

    try {
      const params = { page: this.data.page, limit: this.data.limit };
      if (this.data.categoryId) {
        params.category_id = this.data.categoryId;
      }

      const response = await api.admin.service.list(params);

      if (response.code === 200) {
        const { services, total, page } = response.data;

        if (reset) {
          this.setData({
            services,
            total,
            page,
            empty: services.length === 0,
          });
        } else {
          this.setData({
            services: [...this.data.services, ...services],
            total,
            page,
          });
        }

        this.setData({ noMore: services.length < this.data.limit });
      }
    } catch (error) {
      wx.showToast({
        title: 'Failed to load services',
        icon: 'error',
      });
    } finally {
      this.setData({ loading: false, loadingMore: false });
    }
  },

  /**
   * Handle reach bottom for infinite scroll
   */
  onReachBottom() {
    if (!this.data.noMore && !this.data.loadingMore) {
      this.setData({ page: this.data.page + 1 });
      this.loadServices(false);
    }
  },

  /**
   * Show add/edit form
   */
  onCreateTap() {
    this.setData({
      showForm: true,
      formData: {
        id: null,
        name: '',
        description: '',
        price: '',
        category_id: '',
        status: 'offline',
        sort_order: 0,
        images: [],
      },
    });
  },

  /**
   * Edit existing service
   */
  onEditTap(e) {
    const service = this.data.services[e.currentTarget.dataset.index];
    this.setData({
      showForm: true,
      formData: {
        id: service.id,
        name: service.name,
        description: service.description,
        price: service.price,
        category_id: service.category_id,
        status: service.status,
        sort_order: service.sort_order,
        images: service.images || [],
      },
    });
  },

  /**
   * Delete service
   */
  async onDeleteTap(e) {
    const serviceId = this.data.services[e.currentTarget.dataset.index].id;

    wx.showModal({
      title: 'Confirm Delete',
      content: 'Delete this service?',
      confirmText: 'Yes',
      success: async (res) => {
        if (res.confirm) {
          try {
            const response = await api.admin.service.delete(serviceId);
            if (response.code === 200) {
              wx.showToast({
                title: 'Service deleted',
                icon: 'success',
              });
              this.loadServices(true);
            }
          } catch (error) {
            wx.showToast({
              title: 'Delete failed',
              icon: 'error',
            });
          }
        }
      },
    });
  },

  /**
   * Handle form input
   */
  onFormInput(e) {
    const { field } = e.currentTarget.dataset;
    const formData = { ...this.data.formData };
    formData[field] = e.detail.value;
    this.setData({ formData });
  },

  /**
   * Submit form (create or update)
   */
  async onFormSubmit() {
    const { formData } = this.data;

    if (!formData.name || !formData.price || !formData.category_id) {
      wx.showToast({
        title: 'Please fill all required fields',
        icon: 'error',
      });
      return;
    }

    try {
      let response;
      if (formData.id) {
        response = await api.admin.service.update(formData.id, formData);
      } else {
        response = await api.admin.service.create(formData);
      }

      if (response.code === 200 || response.code === 201) {
        wx.showToast({
          title: formData.id ? 'Updated' : 'Created',
          icon: 'success',
        });
        this.setData({ showForm: false });
        this.loadServices(true);
      }
    } catch (error) {
      wx.showToast({
        title: 'Save failed',
        icon: 'error',
      });
    }
  },

  /**
   * Close form
   */
  onFormCancel() {
    this.setData({ showForm: false });
  },

  /**
   * TODO: Implement WXML structure
   * - Add button to create new service
   * - Service list with:
   *   - Service name, price, status badge
   *   - Edit button
   *   - Delete button with confirmation
   * - Modal form with fields:
   *   - Name input
   *   - Description textarea
   *   - Price input
   *   - Category dropdown
   *   - Status toggle (online/offline)
   *   - Sort order input
   *   - Submit/Cancel buttons
   */
});
