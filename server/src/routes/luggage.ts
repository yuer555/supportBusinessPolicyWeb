import { Router } from 'express';
import {
  getLuggagePricingList,
  getLuggagePricingById,
  createLuggagePricing,
  updateLuggagePricing,
  deleteLuggagePricing,
  suspendLuggagePricing,
  batchSuspend,
  batchDelete,
  validateLuggagePricing,
  copyLuggagePricing,
} from '../controllers/luggageController';

const router = Router();

// 查询列表
router.get('/luggage-pricing', getLuggagePricingList);

// 批量挂起
router.post('/luggage-pricing/batch/suspend', batchSuspend);

// 批量删除
router.post('/luggage-pricing/batch/delete', batchDelete);

// 校验
router.post('/luggage-pricing/validate', validateLuggagePricing);

// 复制（必须在 :id 路由之前）
router.post('/luggage-pricing/:id/copy', copyLuggagePricing);

// 挂起（必须在 :id 路由之前）
router.put('/luggage-pricing/:id/suspend', suspendLuggagePricing);

// 创建
router.post('/luggage-pricing', createLuggagePricing);

// 获取详情
router.get('/luggage-pricing/:id', getLuggagePricingById);

// 更新
router.put('/luggage-pricing/:id', updateLuggagePricing);

// 删除
router.delete('/luggage-pricing/:id', deleteLuggagePricing);

export default router;
