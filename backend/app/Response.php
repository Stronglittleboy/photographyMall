<?php

namespace App;

/**
 * Unified JSON Response Handler
 * Standardizes all API responses with consistent structure
 */
class Response
{
    /**
     * Send success response
     */
    public static function success($data = null, string $message = 'Success', int $code = 200): void
    {
        self::json([
            'code' => $code,
            'message' => $message,
            'data' => $data,
        ], $code);
    }

    /**
     * Send error response
     */
    public static function error(string $message = 'Error', int $code = 400, $data = null): void
    {
        self::json([
            'code' => $code,
            'message' => $message,
            'data' => $data,
        ], $code);
    }

    /**
     * Send unauthorized response (401)
     */
    public static function unauthorized(string $message = 'Unauthorized'): void
    {
        self::error($message, 401);
    }

    /**
     * Send forbidden response (403)
     */
    public static function forbidden(string $message = 'Forbidden'): void
    {
        self::error($message, 403);
    }

    /**
     * Send not found response (404)
     */
    public static function notFound(string $message = 'Not Found'): void
    {
        self::error($message, 404);
    }

    /**
     * Send validation error response
     */
    public static function validationError(array $errors): void
    {
        self::error('Validation failed', 400, ['errors' => $errors]);
    }

    /**
     * Send server error response (500)
     */
    public static function serverError(string $message = 'Internal Server Error'): void
    {
        self::error($message, 500);
    }

    /**
     * Send raw JSON response
     */
    private static function json(array $data, int $statusCode = 200): void
    {
        http_response_code($statusCode);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
        exit;
    }
}
