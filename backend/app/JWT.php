<?php

namespace App;

use Exception;

/**
 * JWT Token Handler
 * Implementation of JWT (JSON Web Tokens) with HS256 algorithm
 */
class JWT
{
    private static $algorithm = 'HS256';
    private static $secret;

    /**
     * Initialize JWT with secret from config
     */
    public static function init(): void
    {
        $config = require __DIR__ . '/../config/app.php';
        self::$secret = $config['jwt']['secret'] ?? 'default-secret';
    }

    /**
     * Encode and sign a JWT token
     *
     * @param array $payload Token payload (user_id, role, etc.)
     * @param int $expiresIn Duration in seconds (default: 24 hours)
     */
    public static function encode(array $payload, int $expiresIn = null): string
    {
        self::init();

        if ($expiresIn === null) {
            $config = require __DIR__ . '/../config/app.php';
            $expiresIn = $config['jwt']['expiration'] ?? 86400;
        }

        $header = [
            'alg' => self::$algorithm,
            'typ' => 'JWT',
        ];

        $payload['iat'] = time();
        $payload['exp'] = time() + $expiresIn;

        $headerEncoded = self::base64UrlEncode(json_encode($header));
        $payloadEncoded = self::base64UrlEncode(json_encode($payload));

        $signature = hash_hmac(
            'sha256',
            "$headerEncoded.$payloadEncoded",
            self::$secret,
            true
        );
        $signatureEncoded = self::base64UrlEncode($signature);

        return "$headerEncoded.$payloadEncoded.$signatureEncoded";
    }

    /**
     * Decode and verify a JWT token
     *
     * @throws Exception If token is invalid or expired
     */
    public static function decode(string $token): array
    {
        self::init();

        $parts = explode('.', $token);
        if (count($parts) !== 3) {
            throw new Exception('Invalid token format');
        }

        list($headerEncoded, $payloadEncoded, $signatureEncoded) = $parts;

        // Verify signature
        $signature = hash_hmac(
            'sha256',
            "$headerEncoded.$payloadEncoded",
            self::$secret,
            true
        );
        $expectedSignature = self::base64UrlEncode($signature);

        if (!hash_equals($signatureEncoded, $expectedSignature)) {
            throw new Exception('Invalid token signature');
        }

        // Decode payload
        $payload = json_decode(self::base64UrlDecode($payloadEncoded), true);

        // Check expiration
        if (isset($payload['exp']) && $payload['exp'] < time()) {
            throw new Exception('Token expired');
        }

        return $payload;
    }

    /**
     * Base64 URL encode
     */
    private static function base64UrlEncode(string $data): string
    {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }

    /**
     * Base64 URL decode
     */
    private static function base64UrlDecode(string $data): string
    {
        return base64_decode(strtr($data, '-_', '+/') . str_repeat('=', strlen($data) % 4));
    }
}
