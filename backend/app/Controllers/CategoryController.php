<?php

namespace App\Controllers;

use App\Response;
use App\Models\Category;

/**
 * Category Controller
 * Handles service category browsing
 */
class CategoryController
{
    private $categoryModel;

    public function __construct()
    {
        $this->categoryModel = new Category();
    }

    /**
     * GET /categories
     * List all categories with optional active filter
     */
    public function list()
    {
        $isActive = $_GET['is_active'] ?? null;

        try {
            if ($isActive === 'true' || $isActive === '1') {
                $categories = $this->categoryModel->findActive();
            } else {
                $categories = $this->categoryModel->findAll();
            }

            Response::success(['categories' => $categories]);
        } catch (\Exception $e) {
            Response::serverError('Failed to fetch categories: ' . $e->getMessage());
        }
    }
}
