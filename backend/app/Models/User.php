<?php

namespace App\Models;

/**
 * User Model
 * Handles user-related database queries
 */
class User extends Model
{
    protected $table = 'users';

    /**
     * Find user by mobile number
     */
    public function findByMobile(string $mobile)
    {
        $sql = "SELECT * FROM {$this->table} WHERE mobile = ? AND is_active = 1 LIMIT 1";
        return $this->rawQueryOne($sql, [$mobile]);
    }

    /**
     * Check if user exists by mobile
     */
    public function existsByMobile(string $mobile): bool
    {
        $sql = "SELECT COUNT(*) FROM {$this->table} WHERE mobile = ?";
        return (int)$this->db->queryScalar($sql, [$mobile]) > 0;
    }

    /**
     * Find all admin users
     */
    public function findAdmins(): array
    {
        $sql = "SELECT id, mobile, nickname FROM {$this->table} WHERE role = 'admin' AND is_active = 1";
        return $this->rawQuery($sql);
    }

    /**
     * Create user with hashed password
     */
    public function createUser(array $data): int
    {
        if (isset($data['password'])) {
            $data['password_hash'] = password_hash($data['password'], PASSWORD_BCRYPT);
            unset($data['password']);
        }

        $data['is_active'] = $data['is_active'] ?? 1;
        $data['role'] = $data['role'] ?? 'user';
        $data['created_at'] = date('Y-m-d H:i:s');

        return $this->create($data);
    }

    /**
     * Verify password
     */
    public function verifyPassword(string $password, string $hash): bool
    {
        return password_verify($password, $hash);
    }
}
