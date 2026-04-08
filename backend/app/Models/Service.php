<?php

namespace App\Models;

/**
 * Service Model
 * Handles service product-related database queries
 */
class Service extends Model
{
    protected $table = 'services';

    /**
     * Find only online services
     */
    public function findOnline(array $filters = []): array
    {
        $sql = "SELECT * FROM {$this->table} WHERE status = 'online'";
        $params = [];

        if (!empty($filters['category_id'])) {
            $sql .= " AND category_id = ?";
            $params[] = $filters['category_id'];
        }

        if (!empty($filters['keyword'])) {
            $sql .= " AND (name LIKE ? OR description LIKE ?)";
            $keyword = '%' . $filters['keyword'] . '%';
            $params[] = $keyword;
            $params[] = $keyword;
        }

        $sql .= " ORDER BY sort_order ASC";

        return $this->rawQuery($sql, $params);
    }

    /**
     * Find services by category
     */
    public function findByCategory($categoryId): array
    {
        $sql = "SELECT * FROM {$this->table} 
                WHERE category_id = ? AND status = 'online'
                ORDER BY sort_order ASC";
        return $this->rawQuery($sql, [$categoryId]);
    }

    /**
     * Find with pagination
     */
    public function paginate(int $page = 1, int $limit = 10, array $filters = []): array
    {
        $offset = ($page - 1) * $limit;

        $sql = "SELECT * FROM {$this->table} WHERE status = 'online'";
        $params = [];

        if (!empty($filters['category_id'])) {
            $sql .= " AND category_id = ?";
            $params[] = $filters['category_id'];
        }

        if (!empty($filters['keyword'])) {
            $sql .= " AND (name LIKE ? OR description LIKE ?)";
            $keyword = '%' . $filters['keyword'] . '%';
            $params[] = $keyword;
            $params[] = $keyword;
        }

        $sql .= " ORDER BY sort_order ASC LIMIT ? OFFSET ?";
        $params[] = $limit;
        $params[] = $offset;

        return $this->rawQuery($sql, $params);
    }

    /**
     * Count services with filters
     */
    public function countFiltered(array $filters = []): int
    {
        $sql = "SELECT COUNT(*) FROM {$this->table} WHERE status = 'online'";
        $params = [];

        if (!empty($filters['category_id'])) {
            $sql .= " AND category_id = ?";
            $params[] = $filters['category_id'];
        }

        if (!empty($filters['keyword'])) {
            $sql .= " AND (name LIKE ? OR description LIKE ?)";
            $keyword = '%' . $filters['keyword'] . '%';
            $params[] = $keyword;
            $params[] = $keyword;
        }

        return (int)$this->db->queryScalar($sql, $params);
    }

    /**
     * Find with category info
     */
    public function findWithCategory($id)
    {
        $sql = "SELECT s.*, c.name as category_name 
                FROM {$this->table} s
                LEFT JOIN categories c ON s.category_id = c.id
                WHERE s.id = ? AND s.status = 'online'";
        return $this->rawQueryOne($sql, [$id]);
    }
}
