<?php

namespace App\Middleware;

use App\JWT;
use App\Response;

/**
 * Authentication Middleware
 * Extracts and verifies JWT tokens from Authorization header
 */
class AuthMiddleware
{
    /**
     * Verify JWT token from Authorization header
     * Sets user context in $GLOBALS['auth_user'] on success
     *
     * @throws \Exception If token is missing or invalid
     */
    public static function verify(): array
    {
        $headers = getallheaders();
        $authHeader = $headers['Authorization'] ?? '';

        if (!$authHeader) {
            Response::unauthorized('Missing Authorization header');
        }

        // Extract token from "Bearer <token>"
        if (!preg_match('/^Bearer\s+(.+)$/i', $authHeader, $matches)) {
            Response::unauthorized('Invalid Authorization header format');
        }

        $token = $matches[1];

        try {
            $payload = JWT::decode($token);
            $GLOBALS['auth_user'] = $payload;
            return $payload;
        } catch (\Exception $e) {
            Response::unauthorized('Invalid or expired token: ' . $e->getMessage());
        }
    }

    /**
     * Require admin role
     * Must call verify() first
     */
    public static function requireAdmin(): void
    {
        if (!isset($GLOBALS['auth_user'])) {
            Response::unauthorized('Not authenticated');
        }

        if (($GLOBALS['auth_user']['role'] ?? null) !== 'admin') {
            Response::forbidden('Admin access required');
        }
    }

    /**
     * Require user authentication (any authenticated user)
     * Must call verify() first
     */
    public static function requireAuth(): void
    {
        if (!isset($GLOBALS['auth_user'])) {
            Response::unauthorized('Not authenticated');
        }
    }

    /**
     * Get current authenticated user
     */
    public static function getUser(): ?array
    {
        return $GLOBALS['auth_user'] ?? null;
    }
}
