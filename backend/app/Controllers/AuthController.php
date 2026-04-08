<?php

namespace App\Controllers;

use App\Response;
use App\JWT;
use App\Models\User;

/**
 * Auth Controller
 * Handles user authentication (login, profile)
 */
class AuthController
{
    private $userModel;

    public function __construct()
    {
        $this->userModel = new User();
    }

    /**
     * POST /auth/login
     * Authenticate user and return JWT token
     */
    public function login()
    {
        $data = json_decode(file_get_contents('php://input'), true);

        // Validate required fields
        $errors = [];
        
        if (empty($data['mobile'])) {
            $errors['mobile'] = 'Mobile number is required';
        } elseif (!$this->isValidMobile($data['mobile'])) {
            $errors['mobile'] = 'Invalid mobile number format';
        }

        if (empty($data['password'])) {
            $errors['password'] = 'Password is required';
        }

        if (!empty($errors)) {
            Response::validationError($errors);
        }

        $mobile = $data['mobile'];
        $password = $data['password'];

        // Find user by mobile
        $user = $this->userModel->findByMobile($mobile);

        if (!$user || !$this->userModel->verifyPassword($password, $user['password_hash'])) {
            Response::error('Invalid mobile or password', 401);
        }

        try {
            // Generate JWT token
            $token = JWT::encode([
                'user_id' => $user['id'],
                'mobile' => $user['mobile'],
                'role' => $user['role'],
                'nickname' => $user['nickname'],
            ]);

            Response::success([
                'token' => $token,
                'user' => [
                    'id' => $user['id'],
                    'mobile' => $user['mobile'],
                    'nickname' => $user['nickname'],
                    'avatar_url' => $user['avatar_url'] ?? null,
                    'role' => $user['role'],
                ],
            ], 'Login successful');
        } catch (\Exception $e) {
            Response::serverError('Failed to generate token: ' . $e->getMessage());
        }
    }

    /**
     * GET /auth/profile
     * Get current user profile (requires authentication)
     */
    public function profile()
    {
        // This should be protected by AuthMiddleware
        $token = $this->extractToken();

        if (!$token) {
            Response::unauthorized('Authorization header missing');
        }

        try {
            $payload = JWT::decode($token);
            
            $user = $this->userModel->find($payload['user_id']);

            if (!$user) {
                Response::notFound('User not found');
            }

            Response::success([
                'id' => $user['id'],
                'mobile' => $user['mobile'],
                'nickname' => $user['nickname'],
                'avatar_url' => $user['avatar_url'] ?? null,
                'role' => $user['role'],
            ]);
        } catch (\Exception $e) {
            Response::unauthorized('Invalid token: ' . $e->getMessage());
        }
    }

    /**
     * Helper: Validate mobile number format
     * accepts: 1[3-9]\d{9} (Chinese mobile format)
     */
    private function isValidMobile(string $mobile): bool
    {
        return preg_match('/^1[3-9]\d{9}$/', $mobile) === 1;
    }

    /**
     * Helper: Extract Bearer token from Authorization header
     */
    private function extractToken(): ?string
    {
        $headers = getallheaders();
        $authHeader = $headers['Authorization'] ?? '';

        if (preg_match('/^Bearer\s+(.+)$/i', $authHeader, $matches)) {
            return $matches[1];
        }

        return null;
    }
}
