module.exports = {
  testEnvironment: 'node',
  testMatch: ['<rootDir>/properties/*.property.test.js'],
  transform: {
    '^.+\\.js$': 'babel-jest'
  },
  moduleNameMapper: {
    '^@/(.*)$': '<rootDir>/../$1'
  }
};