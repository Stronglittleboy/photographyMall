<?php

namespace App\Models;

/**
 * Category Model
 * Handles service category-related queries
 */
class Category extends Model
{
    protected $table = 'categories';

    /**
     * Find active categories
     */
    public function findActive(): array
    {
        $sql = "SELECT * FROM {$this->table} WHERE is_active = 1 ORDER BY sort_order ASC";
        return $this->rawQuery($sql);
    }

    /**
     * Find all categories with sort order
     */
    public function findAll(): array
    {
        $sql = "SELECT * FROM {$this->table} ORDER BY sort_order ASC";
        return $this->rawQuery($sql);
    }
}
