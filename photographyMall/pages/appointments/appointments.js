// appointments.js
const mockData = require('../../utils/mock.js');

Page({
  data: {
    appointments: []
  },

  onLoad() {
    this.loadAppointments();
  },

  loadAppointments() {
    this.setData({
      appointments: mockData.userAppointments
    });
  }
});