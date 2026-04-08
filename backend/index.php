<?php

/**
 * Application Entry Point
 * Handles HTTP requests, routing, and authentication
 */

// Load environment variables
if (file_exists(__DIR__ . '/.env')) {
    $env = parse_ini_file(__DIR__ . '/.env');
    foreach ($env as $key => $value) {
        putenv("$key=$value");
    }
}

// PSR-4 Autoloading
spl_autoload_register(function ($class) {
    $prefix = 'App\\';
    $baseDir = __DIR__ . '/app/';

    if (strpos($class, $prefix) === 0) {
        $relativeClass = substr($class, strlen($prefix));
        $file = $baseDir . str_replace('\\', '/', $relativeClass) . '.php';

        if (file_exists($file)) {
            require $file;
        }
    }
});

use App\Response;
use App\Middleware\AuthMiddleware;

// CORS Headers
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');
header('Content-Type: application/json; charset=utf-8');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(200);
    exit;
}

// Parse request
$method = $_SERVER['REQUEST_METHOD'];
$path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH);

// Remove base path if needed
if (strpos($path, '/api') === 0) {
    $path = substr($path, 4);
}

// Load routes
$routes = require __DIR__ . '/routes/api.php';

// Find matching route
$matchedRoute = null;
$routeParams = [];

foreach ($routes as $routePattern => $handler) {
    list($routeMethod, $routePath) = explode(' ', $routePattern);

    if ($routeMethod !== $method) {
        continue;
    }

    // Convert route pattern to regex
    $pattern = preg_replace('/:[a-z_]+/', '([0-9]+)', $routePath);
    $pattern = '^' . $pattern . '$';

    if (preg_match("/$pattern/", $path, $matches)) {
        $matchedRoute = $handler;
        $routeParams = array_slice($matches, 1);
        break;
    }
}

if (!$matchedRoute) {
    Response::notFound('Route not found');
}

// Handle authentication for protected routes
$publicRoutes = ['POST /auth/login', 'GET /categories', 'GET /services', 'GET /services/:id'];
$currentRoute = "$method $path";

$isPublic = false;
foreach ($publicRoutes as $publicRoute) {
    $pattern = preg_replace('/:[a-z_]+/', '[0-9]+', $publicRoute);
    $pattern = str_replace('/', '\/', $pattern);
    if (preg_match("/^$pattern$/", "$method $path")) {
        $isPublic = true;
        break;
    }
}

if (!$isPublic) {
    AuthMiddleware::verify();
}

// Instantiate controller and call method
list($controllerName, $method) = $matchedRoute;
$controllerClass = "App\\Controllers\\$controllerName";

try {
    $controller = new $controllerClass();
    
    if (!empty($routeParams)) {
        call_user_func_array([$controller, $method], $routeParams);
    } else {
        $controller->$method();
    }
} catch (\Exception $e) {
    Response::serverError('Error: ' . $e->getMessage());
}
