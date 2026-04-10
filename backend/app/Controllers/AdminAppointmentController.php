<?php

namespace App\Controllers;

use App\Response;
use App\Models\Appointment;
use App\Middleware\AuthMiddleware;

/**
 * Admin Appointment Controller
 * Handles admin operations on appointments (Task 4.3-4.4)
 */
class AdminAppointmentController
{
    private $appointmentModel;

    public function __construct()
    {
        $this->appointmentModel = new Appointment();
    }

    /**
     * GET /admin/appointments
     * List all appointments with filtering
     */
    public function list()
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 20);
        $offset = ($page - 1) * $limit;
        $status = $_GET['status'] ?? null;
        $dateFrom = $_GET['date_from'] ?? null;
        $dateTo = $_GET['date_to'] ?? null;

        try {
            $sql = "SELECT a.*, s.name as service_name, u.mobile as user_mobile, u.nickname
                    FROM appointments a
                    JOIN services s ON a.service_id = s.id
                    JOIN users u ON a.user_id = u.id
                    WHERE 1=1";
            
            $params = [];

            if ($status) {
                $sql .= " AND a.status = ?";
                $params[] = $status;
            }

            if ($dateFrom) {
                $sql .= " AND a.appointment_date >= ?";
                $params[] = $dateFrom;
            }

            if ($dateTo) {
                $sql .= " AND a.appointment_date <= ?";
                $params[] = $dateTo;
            }

            // Count total
            $countSql = str_replace(
                'SELECT a.*, s.name, u.mobile, u.nickname',
                'SELECT COUNT(*)',
                $sql
            );
            $total = (int)$this->appointmentModel->db->queryScalar($countSql, $params);

            // Paginate
            $sql .= " ORDER BY a.appointment_date DESC, a.appointment_time DESC LIMIT ? OFFSET ?";
            $params[] = $limit;
            $params[] = $offset;

            $appointments = $this->appointmentModel->db->query($sql, $params);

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
     * PUT /admin/appointments/:id/confirm
     * Confirm appointment
     */
    public function confirm($id)
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $appointment = $this->appointmentModel->find($id);
        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        if ($appointment['status'] !== 'pending') {
            Response::error('Only pending appointments can be confirmed', 400);
        }

        try {
            $this->appointmentModel->update($id, [
                'status' => 'confirmed',
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            Response::success(['id' => $id, 'status' => 'confirmed'], 'Appointment confirmed');
        } catch (\Exception $e) {
            Response::serverError('Failed to confirm appointment: ' . $e->getMessage());
        }
    }

    /**
     * PUT /admin/appointments/:id/complete
     * Mark appointment as completed
     */
    public function complete($id)
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $appointment = $this->appointmentModel->find($id);
        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        if (!in_array($appointment['status'], ['pending', 'confirmed'])) {
            Response::error('Cannot complete appointment with status: ' . $appointment['status'], 400);
        }

        try {
            $this->appointmentModel->update($id, [
                'status' => 'completed',
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            Response::success(['id' => $id, 'status' => 'completed'], 'Appointment completed');
        } catch (\Exception $e) {
            Response::serverError('Failed to complete appointment: ' . $e->getMessage());
        }
    }

    /**
     * PUT /admin/appointments/:id/cancel
     * Admin cancel appointment
     */
    public function cancel($id)
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $appointment = $this->appointmentModel->find($id);
        if (!$appointment) {
            Response::notFound('Appointment not found');
        }

        if ($appointment['status'] === 'cancelled') {
            Response::error('Appointment is already cancelled', 400);
        }

        $data = json_decode(file_get_contents('php://input'), true);
        $reason = $data['reason'] ?? 'Cancelled by admin';

        try {
            $this->appointmentModel->update($id, [
                'status' => 'cancelled',
                'cancel_reason' => $reason,
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            Response::success(['id' => $id, 'status' => 'cancelled'], 'Appointment cancelled');
        } catch (\Exception $e) {
            Response::serverError('Failed to cancel appointment: ' . $e->getMessage());
        }
    }

    /**
     * GET /admin/appointments/stats
     * Get appointment statistics
     */
    public function stats()
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        try {
            $sql = "SELECT 
                status,
                COUNT(*) as count
                FROM appointments
                GROUP BY status";

            $stats = $this->appointmentModel->db->query($sql);

            $formattedStats = [
                'total' => 0,
                'pending' => 0,
                'confirmed' => 0,
                'completed' => 0,
                'cancelled' => 0,
            ];

            foreach ($stats as $stat) {
                $formattedStats[$stat['status']] = (int)$stat['count'];
                $formattedStats['total'] += (int)$stat['count'];
            }

            Response::success($formattedStats);
        } catch (\Exception $e) {
            Response::serverError('Failed to fetch statistics: ' . $e->getMessage());
        }
    }
}
