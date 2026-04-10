<?php

/**
 * API Routes
 * Defines all HTTP routes and their handlers
 */

return [
    // Authentication routes
    'POST /auth/login' => ['AuthController', 'login'],
    'GET /auth/profile' => ['AuthController', 'profile'],

    // Category routes
    'GET /categories' => ['CategoryController', 'list'],

    // Service routes
    'GET /services' => ['ServiceController', 'list'],
    'GET /services/:id' => ['ServiceController', 'detail'],

    // Appointment routes
    'POST /appointments' => ['AppointmentController', 'create'],
    'GET /appointments' => ['AppointmentController', 'list'],
    'GET /appointments/:id' => ['AppointmentController', 'detail'],
    'PUT /appointments/:id' => ['AppointmentController', 'update'],
    'PUT /appointments/:id/cancel' => ['AppointmentController', 'cancel'],

    // Admin routes - Services
    'GET /admin/services' => ['AdminServiceController', 'list'],
    'POST /admin/services' => ['AdminServiceController', 'create'],
    'PUT /admin/services/:id' => ['AdminServiceController', 'update'],
    'DELETE /admin/services/:id' => ['AdminServiceController', 'delete'],

    // Admin routes - Appointments
    'GET /admin/appointments' => ['AdminAppointmentController', 'list'],
    'PUT /admin/appointments/:id/confirm' => ['AdminAppointmentController', 'confirm'],
    'PUT /admin/appointments/:id/complete' => ['AdminAppointmentController', 'complete'],
    'PUT /admin/appointments/:id/cancel' => ['AdminAppointmentController', 'cancel'],
    'GET /admin/appointments/stats' => ['AdminAppointmentController', 'stats'],
];
