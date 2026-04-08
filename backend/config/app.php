<?php
/**
 * Application Configuration
 */

return [
    'env' => getenv('APP_ENV') ?: 'production',
    'debug' => (bool)(getenv('APP_DEBUG') ?: false),
    'jwt' => [
        'secret' => getenv('JWT_SECRET') ?: 'default-secret-key',
        'algorithm' => getenv('JWT_ALGORITHM') ?: 'HS256',
        'expiration' => (int)(getenv('JWT_EXPIRATION') ?: 86400),
    ],
];
