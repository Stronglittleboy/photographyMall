<?php

namespace App\Models;

use App\Database;

/**
 * Base Model Class
 * Provides common CRUD operations for all models
 */
abstract class Model
{
    protected $table;
    protected $primaryKey = 'id';
    protected $db;

    public function __construct()
    {
        $this->db = Database::getInstance();
    }

    /**
     * Get all records
     */
    public function all(): array
    {
        $sql = "SELECT * FROM {$this->table}";
        return $this->db->query($sql);
    }

    /**
     * Find record by primary key
     */
    public function find($id)
    {
        $sql = "SELECT * FROM {$this->table} WHERE {$this->primaryKey} = ?";
        return $this->db->queryOne($sql, [$id]);
    }

    /**
     * Create new record
     */
    public function create(array $data): int
    {
        $columns = array_keys($data);
        $placeholders = array_fill(0, count($columns), '?');
        
        $columnsStr = implode(', ', $columns);
        $placeholdersStr = implode(', ', $placeholders);
        
        $sql = "INSERT INTO {$this->table} ({$columnsStr}) VALUES ({$placeholdersStr})";
        
        $this->db->execute($sql, array_values($data));
        return $this->db->lastInsertId();
    }

    /**
     * Update record
     */
    public function update($id, array $data): int
    {
        $sets = [];
        foreach (array_keys($data) as $column) {
            $sets[] = "{$column} = ?";
        }
        $setStr = implode(', ', $sets);
        
        $values = array_values($data);
        $values[] = $id;
        
        $sql = "UPDATE {$this->table} SET {$setStr} WHERE {$this->primaryKey} = ?";
        return $this->db->execute($sql, $values);
    }

    /**
     * Delete record
     */
    public function delete($id): int
    {
        $sql = "DELETE FROM {$this->table} WHERE {$this->primaryKey} = ?";
        return $this->db->execute($sql, [$id]);
    }

    /**
     * Count records
     */
    public function count(array $where = []): int
    {
        $sql = "SELECT COUNT(*) FROM {$this->table}";
        
        if (!empty($where)) {
            $conditions = [];
            $values = [];
            foreach ($where as $column => $value) {
                $conditions[] = "{$column} = ?";
                $values[] = $value;
            }
            $sql .= " WHERE " . implode(' AND ', $conditions);
            return (int)$this->db->queryScalar($sql, $values);
        }
        
        return (int)$this->db->queryScalar($sql);
    }

    /**
     * Query with custom SQL
     */
    protected function rawQuery(string $sql, array $params = []): array
    {
        return $this->db->query($sql, $params);
    }

    /**
     * Query one with custom SQL
     */
    protected function rawQueryOne(string $sql, array $params = [])
    {
        return $this->db->queryOne($sql, $params);
    }
}
