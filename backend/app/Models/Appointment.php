<?php

namespace App\Models;

/**
 * Appointment Model
 * Handles appointment-related database queries
 */
class Appointment extends Model
{
    protected $table = 'appointments';

    /**
     * Find appointments by user ID with service details
     */
    public function findByUser($userId, array $filters = []): array
    {
        $sql = "SELECT a.*, s.name as service_name, s.description 
                FROM {$this->table} a
                JOIN services s ON a.service_id = s.id
                WHERE a.user_id = ?";
        
        $params = [$userId];

        // Optional status filter
        if (!empty($filters['status'])) {
            $sql .= " AND a.status = ?";
            $params[] = $filters['status'];
        }

        // Optional pagination
        if (!empty($filters['limit'])) {
            $offset = $filters['offset'] ?? 0;
            $sql .= " LIMIT ? OFFSET ?";
            $params[] = $filters['limit'];
            $params[] = $offset;
        }

        $sql .= " ORDER BY a.appointment_date DESC";

        return $this->rawQuery($sql, $params);
    }

    /**
     * Find appointments by date (for checking availability)
     */
    public function findByDate(string $date, $serviceId = null): array
    {
        $sql = "SELECT * FROM {$this->table} 
                WHERE appointment_date = ? AND status IN ('pending', 'confirmed')";
        
        $params = [$date];

        if ($serviceId) {
            $sql .= " AND service_id = ?";
            $params[] = $serviceId;
        }

        return $this->rawQuery($sql, $params);
    }

    /**
     * Find appointments by status
     */
    public function findByStatus(string $status, array $filters = []): array
    {
        $sql = "SELECT a.*, s.name as service_name, u.mobile as user_mobile
                FROM {$this->table} a
                JOIN services s ON a.service_id = s.id
                JOIN users u ON a.user_id = u.id
                WHERE a.status = ?";
        
        $params = [$status];

        if (!empty($filters['limit'])) {
            $offset = $filters['offset'] ?? 0;
            $sql .= " LIMIT ? OFFSET ?";
            $params[] = $filters['limit'];
            $params[] = $offset;
        }

        return $this->rawQuery($sql, $params);
    }

    /**
     * Check if appointment slot is available (no conflict)
     */
    public function isSlotAvailable(int $serviceId, string $date, string $time): bool
    {
        $sql = "SELECT COUNT(*) FROM {$this->table} 
                WHERE service_id = ? AND appointment_date = ? 
                AND appointment_time = ? AND status IN ('pending', 'confirmed')";
        
        $count = (int)$this->db->queryScalar($sql, [$serviceId, $date, $time]);
        return $count === 0;
    }

    /**
     * Count pending appointments for user
     */
    public function countPending($userId): int
    {
        return $this->count(['user_id' => $userId, 'status' => 'pending']);
    }

    /**
     * Get appointment with complete service info
     */
    public function getWithServiceDetails($appointmentId)
    {
        $sql = "SELECT a.*, s.name as service_name, s.description, s.price,
                c.name as category_name, u.mobile as user_mobile
                FROM {$this->table} a
                JOIN services s ON a.service_id = s.id
                JOIN categories c ON s.category_id = c.id
                JOIN users u ON a.user_id = u.id
                WHERE a.id = ?";
        
        return $this->rawQueryOne($sql, [$appointmentId]);
    }
}
