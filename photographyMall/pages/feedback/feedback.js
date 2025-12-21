// feedback.js
Page({
  data: {
    feedbackType: 'suggestion',
    feedbackContent: '',
    contactInfo: '',
    typeOptions: [
      { value: 'suggestion', label: '建议' },
      { value: 'complaint', label: '投诉' },
      { value: 'praise', label: '表扬' },
      { value: 'other', label: '其他' }
    ]
  },

  onTypeChange(e) {
    this.setData({
      feedbackType: e.detail.value
    });
  },

  onContentInput(e) {
    this.setData({
      feedbackContent: e.detail.value
    });
  },

  onContactInput(e) {
    this.setData({
      contactInfo: e.detail.value
    });
  },

  onSubmit() {
    const { feedbackContent, contactInfo } = this.data;
    
    if (!feedbackContent.trim()) {
      xhs.showToast({
        title: '请输入反馈内容',
        icon: 'none'
      });
      return;
    }

    xhs.showLoading({ title: '提交中...' });
    
    setTimeout(() => {
      xhs.hideLoading();
      xhs.showToast({
        title: '提交成功',
        icon: 'success',
        success: () => {
          setTimeout(() => {
            xhs.navigateBack();
          }, 1500);
        }
      });
    }, 1000);
  }
});