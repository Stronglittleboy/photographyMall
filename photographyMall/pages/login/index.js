/**
 * Pages - Login
 * Task 4.2: User login page with authentication
 * Handles user authentication via mobile + password
 */

Page({
  data: {
    mobile: '',
    password: '',
    loading: false,
    submitted: false,
    errors: {},
  },

  /**
   * Lifecycle: Page load
   * Check if already logged in (redirect to index)
   */
  onLoad() {
    // Check existing login
    const isLoggedIn = wx.getStorageSync('auth_token');
    if (isLoggedIn) {
      // User already logged in, redirect to index
      setTimeout(() => {
        wx.navigateTo({ url: '/pages/index/index' });
      }, 500);
    }
  },

  /**
   * Handle mobile input change
   */
  onMobileInput(e) {
    this.setData({ mobile: e.detail.value, submitted: false });
    this.validateMobile();
  },

  /**
   * Handle password input change
   */
  onPasswordInput(e) {
    this.setData({ password: e.detail.value, submitted: false });
    this.validatePassword();
  },

  /**
   * Validate mobile format (1[3-9]\d{9})
   */
  validateMobile() {
    const { mobile } = this.data;
    const errors = { ...this.data.errors };

    if (!mobile) {
      errors.mobile = 'Mobile number is required';
    } else if (!/^1[3-9]\d{9}$/.test(mobile)) {
      errors.mobile = 'Invalid mobile number format';
    } else {
      delete errors.mobile;
    }

    this.setData({ errors });
    return !errors.mobile;
  },

  /**
   * Validate password (min 6 chars)
   */
  validatePassword() {
    const { password } = this.data;
    const errors = { ...this.data.errors };

    if (!password) {
      errors.password = 'Password is required';
    } else if (password.length < 6) {
      errors.password = 'Password must be at least 6 characters';
    } else {
      delete errors.password;
    }

    this.setData({ errors });
    return !errors.password;
  },

  /**
   * Validate all fields
   */
  validateForm() {
    const mobileValid = this.validateMobile();
    const passwordValid = this.validatePassword();
    return mobileValid && passwordValid;
  },

  /**
   * Handle submit button tap
   */
  async onLoginTap() {
    if (!this.validateForm()) {
      return;
    }

    const { mobile, password } = this.data;

    this.setData({ loading: true });

    try {
      const response = await api.auth.login({ mobile, password });

      if (response.code === 200) {
        // Save login info
        const { token, user } = response.data;
        wx.setStorageSync('auth_token', token);
        wx.setStorageSync('auth_user', JSON.stringify(user));

        // Show success message
        wx.showToast({
          title: 'Login successful',
          icon: 'success',
          duration: 1500,
        });

        // Redirect to index after delay
        setTimeout(() => {
          wx.navigateTo({ url: '/pages/index/index' });
        }, 1500);
      } else {
        wx.showToast({
          title: response.message || 'Login failed',
          icon: 'error',
          duration: 2000,
        });
      }
    } catch (error) {
      wx.showToast({
        title: error.message || 'Network error',
        icon: 'error',
        duration: 2000,
      });
    } finally {
      this.setData({ loading: false });
    }
  },

  /**
   * TODO: Implement WXML structure
   * - Mobile input field
   * - Password input field
   * - Login button
   * - Error messages display
   * - Loading state on button
   */
});
