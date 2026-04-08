<?php

namespace App\Controllers;

use App\Response;
use App\Models\Appointment;
use App\Models\Service;
use App\Middleware\AuthMiddleware;

/**
 * Appointment Controller
 * Handles appointment CRUD operations and booking functionality
 */
class AppointmentController
{
    private $appointmentModel;
    private $serviceModel;

    public function __construct()
    {
        $this->appointmentModel = new Appointment();
        $this->serviceModel = new Service();
    }

    /**
     * POST /appointments
     * Create a new appointment
     */
    public function create()
    {
        // Verify authentication
        $user = AuthMiddleware::verify();
        $userId = $user['user_id'] ?? null;

        if (!$userId) {
            Response::unauthorized('User ID not found in token');
        }

        // Get request data
        $data = json_decode(file_get_contents('php://input'), true);

        // Validate required fields
        $errors = [];
        
        if (empty($data['service_id'])) {
            $errors['service_id'] = 'Service ID is required';
        }
        if (empty($data['appointment_date'])) {
            $errors['appointment_date'] = 'Appointment date is required';
        }
        if (empty($data['appointment_time'])) {
            $errors['appointment_time'] = 'Appointment time is required';
        }

        if (!empty($errors)) {
            Response::validationError($errors);
        }

        $serviceId = $data['service_id'];
        $date = $data['appointment_date'];
        $time = $data['appointment_time'];
        $customerName = $data['customer_name'] ?? '';
        $customerPhone = $data['customer_phone'] ?? '';
        $notes = $data['notes'] ?? '';

        // Validate date is in future
        if (!$this->isFutureDate($date)) {
            Response::error('Appointment date must be in the future', 400);
        }

        // Validate time format (HH:MM)
        if (!$this->isValidTimeFormat($time)) {
            Response::error('Invalid time format. Use HH:MM format (09:00-17:30)', 400);
        }

        // Validate time is within business hours (9:00-17:30)
        if (!$this->isBusinessHours($time)) {
            Response::error('Appointments available from 09:00 to 17:30', 400);
        }

        // Verify service exists and is online
        $service = $this->serviceModel->find($serviceId);
        if (!$service || $service['status'] !== 'online') {
            Response::notFound('Service not found or not available');
        }

        // Check for appointment slot conflict
        if (!$this->appointmentModel->isSlotAvailable($serviceId, $date, $time)) {
            Response::error('This time slot is already booked', 400, ['conflict' => true]);
        }

        // Create appointment
        try {
            $appointmentId = $this->appointmentModel->create([
                'user_id' => $userId,
                'service_id' => $serviceId,
                'appointment_date' => $date,
                'appointment_time' => $time,
                'customer_name' => $customerName,
                'customer_phone' => $customerPhone,
                'notes' => $notes,
                'status' => 'pending',
                'created_at' => date('Y-m-d H:i:s'),
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            $appointment = $this->appointmentModel->getWithServiceDetails($appointmentId);
            Response::success($appointment, 'Appointment created successfully', 201);
        } catch (\Exception $e) {
            Response::serverError('Failed to create appointment: ' . $e->getMessage());
        }
    }

    /**
     * GET /appointments
     * List user's appointments with optional status filter
     */
    public function list()
    {
        // Verify authentication
        $user = AuthMiddleware::verify();
        $userId = $user['user_id'] ?? null;

        if (!$userId) {
            Response::unauthorized('User ID not found in token');
        }

        // Get query parameters
        $status = $_GET['status'] ?? null;
        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 10);
        $offset = ($page - 1) * $limit;

        $filters = ['limit' => $limit, 'offset' => $offset];
        if ($status) {
            $filters['status'] = $status;
        }

        try {
            $appointments = $this->appointmentModel->findByUser($userId, $filters);

            // Calculate total count
            $sql = "SELECT COUNT(*) FROM appointments WHERE user_id = ?";
            $params = [$userId];
            
            if ($status) {
                $sql .= " AND status = ?";
                $params[] = $status;
            }

            $total = (int)$this->appointmentModel->db->queryScalar($sql, $params);

            Response::success([
                'total' => $total,
                'page' => $page,
                'limit' => $limit,
                'appointments' => $appointments,
            ]);
        } catch (\Exception $e) {
            Response::serverError('Failed to fetch appointments: ' . $e->getMessage());
        }
    }

    /**
     * GET /appointments/{id}
     * Get single appointment details
     */
    public function detail($id)
    {
        // Verify authentication
        $user = AuthMiddleware::verify();
        $userId = $user['user_id'] ?? null;

        if (!$userId) {
            Response::unauthorized('User ID not found in token');
        }

        $appointment = $this->appointmentModel->find($id);

        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        // Verify ownership
        if ($appointment['user_id'] != $userId && ($user['role'] ?? null) !== 'admin') {
            Response::forbidden('You cannot access this appointment');
        }

        $appointmentDetail = $this->appointmentModel->getWithServiceDetails($id);
        Response::success($appointmentDetail);
    }

    /**
     * PUT /appointments/{id}
     * Update appointment (reschedule)
     */
    public function update($id)
    {
        // Verify authentication
        $user = AuthMiddleware::verify();
        $userId = $user['user_id'] ?? null;

        if (!$userId) {
            Response::unauthorized('User ID not found in token');
        }

        $appointment = $this->appointmentModel->find($id);

        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        // Verify ownership
        if ($appointment['user_id'] != $userId) {
            Response::forbidden('You cannot modify this appointment');
        }

        // Only pending appointments can be rescheduled
        if ($appointment['status'] !== 'pending') {
            Response::error('Only pending appointments can be rescheduled', 400);
        }

        // Get request data
        $data = json_decode(file_get_contents('php://input'), true);

        $date = $data['appointment_date'] ?? $appointment['appointment_date'];
        $time = $data['appointment_time'] ?? $appointment['appointment_time'];
        $notes = $data['notes'] ?? $appointment['notes'];

        // Validate date is in future
        if (!$this->isFutureDate($date)) {
            Response::error('Appointment date must be in the future', 400);
        }

        // Validate time format
        if (!$this->isValidTimeFormat($time)) {
            Response::error('Invalid time format. Use HH:MM format', 400);
        }

        // Check for slot conflicts
        if ($date !== $appointment['appointment_date'] || $time !== $appointment['appointment_time']) {
            if (!$this->appointmentModel->isSlotAvailable($appointment['service_id'], $date, $time)) {
                Response::error('This time slot is already booked', 400);
            }
        }

        try {
            $this->appointmentModel->update($id, [
                'appointment_date' => $date,
                'appointment_time' => $time,
                'notes' => $notes,
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            $updatedAppointment = $this->appointmentModel->getWithServiceDetails($id);
            Response::success($updatedAppointment, 'Appointment updated successfully');
        } catch (\Exception $e) {
            Response::serverError('Failed to update appointment: ' . $e->getMessage());
        }
    }

    /**
     * PUT /appointments/{id}/cancel
     * Cancel appointment
     */
    public function cancel($id)
    {
        // Verify authentication
        $user = AuthMiddleware::verify();
        $userId = $user['user_id'] ?? null;

        if (!$userId) {
            Response::unauthorized('User ID not found in token');
        }

        $appointment = $this->appointmentModel->find($id);

        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        // Verify ownership
        if ($appointment['user_id'] != $userId && ($user['role'] ?? null) !== 'admin') {
            Response::forbidden('You cannot cancel this appointment');
        }

        // Check if already cancelled
        if ($appointment['status'] === 'cancelled') {
            Response::error('Appointment is already cancelled', 400);
        }

        // Get cancel reason from request
        $data = json_decode(file_get_contents('php://input'), true);
        $reason = $data['reason'] ?? '';

        try {
            $this->appointmentModel->update($id, [
                'status' => 'cancelled',
                'cancel_reason' => $reason,
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            Response::success(['id' => $id, 'status' => 'cancelled'], 'Appointment cancelled successfully');
        } catch (\Exception $e) {
            Response::serverError('Failed to cancel appointment: ' . $e->getMessage());
        }
    }

    /**
     * Helper: Check if date is in the future
     */
    private function isFutureDate(string $date): bool
    {
        $appointmentDate = strtotime($date);
        $today = strtotime(date('Y-m-d'));
        return $appointmentDate >= $today;
    }

    /**
     * Helper: Validate time format HH:MM
     */
    private function isValidTimeFormat(string $time): bool
    {
        return preg_match('/^\d{2}:\d{2}$/', $time) === 1;
    }

    /**
     * Helper: Check if time is within business hours (9:00-17:30)
     */
    private function isBusinessHours(string $time): bool
    {
        $timeMinutes = strtotime($time) - strtotime('00:00');
        $startMinutes = strtotime('09:00') - strtotime('00:00');
        $endMinutes = strtotime('17:30') - strtotime('00:00');

        return $timeMinutes >= $startMinutes && $timeMinutes <= $endMinutes;
    }
}
