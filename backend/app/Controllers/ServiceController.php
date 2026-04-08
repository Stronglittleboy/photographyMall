<?php

namespace App\Controllers;

use App\Response;
use App\Models\Service;

/**
 * Service Controller
 * Handles service product browsing and filtering
 */
class ServiceController
{
    private $serviceModel;

    public function __construct()
    {
        $this->serviceModel = new Service();
    }

    /**
     * GET /services
     * List services with pagination, filtering, and search
     */
    public function list()
    {
        $page = (int)($_GET['page'] ?? 1);
        $limit = (int)($_GET['limit'] ?? 10);
        $categoryId = $_GET['category_id'] ?? null;
        $keyword = $_GET['keyword'] ?? null;

        if ($page < 1) $page = 1;
        if ($limit < 1 || $limit > 100) $limit = 10;

        $filters = [];
        if ($categoryId) {
            $filters['category_id'] = $categoryId;
        }
        if ($keyword) {
            $filters['keyword'] = $keyword;
        }

        try {
            $total = $this->serviceModel->countFiltered($filters);
            $services = $this->serviceModel->paginate($page, $limit, $filters);

            // Parse images JSON for each service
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
     * GET /services/{id}
     * Get single service detail
     */
    public function detail($id)
    {
        try {
            $service = $this->serviceModel->findWithCategory($id);

            if (!$service) {
                Response::notFound('Service not found');
            }

            // Parse images JSON
            if (!empty($service['images'])) {
                $service['images'] = json_decode($service['images'], true) ?: [];
            }

            Response::success($service);
        } catch (\Exception $e) {
            Response::serverError('Failed to fetch service: ' . $e->getMessage());
        }
    }
}
