#!/bin/bash

# Quick test for admin login
echo "Testing admin login endpoint..."

curl -v http://localhost:8080/api/v1/auth/admin/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"admin","password":"admin123"}'

echo ""
echo "Done."
