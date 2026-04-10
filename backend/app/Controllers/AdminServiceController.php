<?php

namespace App\Controllers;

use App\Response;
use App\Models\Service;
use App\Middleware\AuthMiddleware;

/**
 * Admin Service Controller
 * Handles admin CRUD operations for services (Task 4.3)
 */
class AdminServiceController
{
    private $serviceModel;

    public function __construct()
    {
        $this->serviceModel = new Service();
    }

    /**
     * GET /admin/services
     * List all services (admin view with offline services)
     */
    public function list()
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 20);
        $offset = ($page - 1) * $limit;
        $categoryId = $_GET['category_id'] ?? null;

        try {
            // Get all services (including offline)
            $sql = "SELECT s.*, c.name as category_name 
                    FROM services s
                    LEFT JOIN categories c ON s.category_id = c.id";
            
            $params = [];

            if ($categoryId) {
                $sql .= " WHERE s.category_id = ?";
                $params[] = $categoryId;
            }

            // Count total
            $countSql = str_replace('SELECT s.*, c.name', 'SELECT COUNT(*)', $sql);
            $total = (int)$this->serviceModel->db->queryScalar($countSql, $params);

            // Paginate
            $sql .= " LIMIT $limit OFFSET $offset";
            $services = $this->serviceModel->db->query($sql, $params);

            // Parse images
            foreach ($services as &$service) {
                if (!empty($service['images'])) {
                    $service['images'] = json_decode($service['images'], true) ?: [];
                }
            }

            Response::success([
                'total' => $total,
                'page' => $page,
                'limit' => $limit,
                'services' => $services,
            ]);
        } catch (\Exception $e) {
            Response::serverError('Failed to fetch services: ' . $e->getMessage());
        }
    }

    /**
     * POST /admin/services
     * Create new service
     */
    public function create()
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $data = json_decode(file_get_contents('php://input'), true);

        // Validate required fields
        $errors = [];
        if (empty($data['name'])) $errors['name'] = 'Service name is required';
        if (empty($data['category_id'])) $errors['category_id'] = 'Category is required';
        if (!isset($data['price'])) $errors['price'] = 'Price is required';

        if (!empty($errors)) {
            Response::validationError($errors);
        }

        try {
            $serviceId = $this->serviceModel->create([
                'category_id' => $data['category_id'],
                'name' => $data['name'],
                'description' => $data['description'] ?? '',
                'price' => $data['price'],
                'images' => json_encode($data['images'] ?? []),
                'status' => $data['status'] ?? 'offline',
                'sort_order' => $data['sort_order'] ?? 0,
                'created_at' => date('Y-m-d H:i:s'),
                'updated_at' => date('Y-m-d H:i:s'),
            ]);

            $service = $this->serviceModel->findWithCategory($serviceId);
            Response::success($service, 'Service created successfully', 201);
        } catch (\Exception $e) {
            Response::serverError('Failed to create service: ' . $e->getMessage());
        }
    }

    /**
     * PUT /admin/services/:id
     * Update service details
     */
    public function update($id)
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $service = $this->serviceModel->find($id);
        if (!$service) {
            Response::notFound('Service not found');
        }

        $data = json_decode(file_get_contents('php://input'), true);

        try {
            $updateData = [];

            if (isset($data['name'])) $updateData['name'] = $data['name'];
            if (isset($data['category_id'])) $updateData['category_id'] = $data['category_id'];
            if (isset($data['description'])) $updateData['description'] = $data['description'];
            if (isset($data['price'])) $updateData['price'] = $data['price'];
            if (isset($data['images'])) $updateData['images'] = json_encode($data['images']);
            if (isset($data['status'])) $updateData['status'] = $data['status'];
            if (isset($data['sort_order'])) $updateData['sort_order'] = $data['sort_order'];

            $updateData['updated_at'] = date('Y-m-d H:i:s');

            $this->serviceModel->update($id, $updateData);

            $updatedService = $this->serviceModel->findWithCategory($id);
            Response::success($updatedService, 'Service updated successfully');
        } catch (\Exception $e) {
            Response::serverError('Failed to update service: ' . $e->getMessage());
        }
    }

    /**
     * DELETE /admin/services/:id
     * Delete service
     */
    public function delete($id)
    {
        // Verify admin access
        AuthMiddleware::verify();
        AuthMiddleware::requireAdmin();

        $service = $this->serviceModel->find($id);
        if (!$service) {
            Response::notFound('Service not found');
        }

        try {
            $this->serviceModel->delete($id);
            Response::success(['id' => $id], 'Service deleted successfully');
        } catch (\Exception $e) {
            Response::serverError('Failed to delete service: ' . $e->getMessage());
        }
    }
}
