// Jest测试环境设置

// 模拟Element Plus
global.ElMessage = {
  error: jest.fn(),
  success: jest.fn(),
  warning: jest.fn(),
  info: jest.fn()
}

// 模拟console方法以避免测试输出干扰
global.console = {
  ...console,
  log: jest.fn(),
  error: jest.fn(),
  warn: jest.fn(),
  info: jest.fn()
}