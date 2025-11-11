import { Request, Response } from 'express';
import {
  LuggagePricing,
  LuggagePricingQueryParams,
  PaginatedResponse,
  ValidationRequest,
  ValidationResponse,
  PriceStatus,
  TripType,
  MeasurementType,
  WeightUnit,
} from '../types/luggage';

// 模拟数据存储（实际项目中应使用数据库）
let luggagePricings: LuggagePricing[] = [
  {
    id: '001',
    pricePolicy: '1PC-23KG-2002JPY',
    airline: 'LJ',
    departure: 'TYO',
    arrival: 'TYO',
    status: PriceStatus.VALID,
    tripType: TripType.ONE_WAY,
    autoPurchase: false,
    supplier: 'supplier1',
    cabin: 'Y',
    departureConfig: {
      type: '机场',
      codes: ['TYO'],
      description: '东京机场',
    },
    arrivalConfig: {
      type: '机场',
      codes: ['TYO'],
      description: '东京机场',
    },
    validTime: '起飞前2小时',
    saleStartDate: '2025-09-10',
    saleEndDate: '2025-09-10',
    travelStartDate: '2025-09-10',
    travelEndDate: '2025-09-10',
    currency: 'CNY',
    measurementType: MeasurementType.BY_PIECE,
    measurementList: [
      {
        count: 1,
        weight: 5,
        weightUnit: WeightUnit.KG,
        firstPrice: 12,
        secondPrice: 12,
      },
      {
        count: 1,
        weight: 10,
        weightUnit: WeightUnit.KG,
        firstPrice: 22,
        secondPrice: 22,
      },
    ],
    luggageSize: {
      length: 12,
      width: 12,
      height: 12,
      totalSize: 12,
      unit: 'cm',
    },
    operationRecords: [
      {
        time: '2025-09-10 12:23',
        operator: '测试',
        action: '编辑',
        status: '挂起',
      },
    ],
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  },
];

// 获取行李报价列表
export const getLuggagePricingList = (req: Request, res: Response) => {
  const query: LuggagePricingQueryParams = req.query;
  const page = Number(query.page) || 1;
  const pageSize = Number(query.pageSize) || 10;

  // 筛选数据
  let filteredData = [...luggagePricings];

  if (query.pricingId) {
    filteredData = filteredData.filter((item) =>
      item.id.includes(query.pricingId!)
    );
  }

  if (query.pricePolicy) {
    filteredData = filteredData.filter((item) =>
      item.pricePolicy.includes(query.pricePolicy!)
    );
  }

  if (query.airline) {
    filteredData = filteredData.filter(
      (item) => item.airline.toUpperCase() === query.airline!.toUpperCase()
    );
  }

  if (query.departure) {
    filteredData = filteredData.filter((item) =>
      item.departure.toUpperCase().includes(query.departure!.toUpperCase())
    );
  }

  if (query.arrival) {
    filteredData = filteredData.filter((item) =>
      item.arrival.toUpperCase().includes(query.arrival!.toUpperCase())
    );
  }

  if (query.status && query.status !== 'all') {
    filteredData = filteredData.filter((item) => item.status === query.status);
  }

  if (query.isExpiringSoon !== undefined) {
    filteredData = filteredData.filter(
      (item) => item.isExpiringSoon === query.isExpiringSoon
    );
  }

  // 分页
  const start = (page - 1) * pageSize;
  const end = start + pageSize;
  const paginatedData = filteredData.slice(start, end);

  const response: PaginatedResponse<LuggagePricing> = {
    data: paginatedData,
    total: filteredData.length,
    page,
    pageSize,
  };

  res.json(response);
};

// 获取单个行李报价详情
export const getLuggagePricingById = (req: Request, res: Response) => {
  const { id } = req.params;
  const pricing = luggagePricings.find((item) => item.id === id);

  if (!pricing) {
    return res.status(404).json({ message: '未找到该行李报价' });
  }

  res.json(pricing);
};

// 创建行李报价
export const createLuggagePricing = (req: Request, res: Response) => {
  const newPricing: LuggagePricing = {
    ...req.body,
    id: `${Date.now()}`, // 生成简单ID
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  };

  luggagePricings.push(newPricing);

  res.status(201).json(newPricing);
};

// 更新行李报价
export const updateLuggagePricing = (req: Request, res: Response) => {
  const { id } = req.params;
  const index = luggagePricings.findIndex((item) => item.id === id);

  if (index === -1) {
    return res.status(404).json({ message: '未找到该行李报价' });
  }

  luggagePricings[index] = {
    ...luggagePricings[index],
    ...req.body,
    id, // 保持ID不变
    updatedAt: new Date().toISOString(),
  };

  res.json(luggagePricings[index]);
};

// 删除行李报价
export const deleteLuggagePricing = (req: Request, res: Response) => {
  const { id } = req.params;
  const index = luggagePricings.findIndex((item) => item.id === id);

  if (index === -1) {
    return res.status(404).json({ message: '未找到该行李报价' });
  }

  // 软删除：更新状态为已删除
  luggagePricings[index].status = PriceStatus.DELETED;
  luggagePricings[index].updatedAt = new Date().toISOString();

  res.json({ message: '删除成功' });
};

// 挂起行李报价
export const suspendLuggagePricing = (req: Request, res: Response) => {
  const { id } = req.params;
  const index = luggagePricings.findIndex((item) => item.id === id);

  if (index === -1) {
    return res.status(404).json({ message: '未找到该行李报价' });
  }

  luggagePricings[index].status = PriceStatus.SUSPENDED;
  luggagePricings[index].updatedAt = new Date().toISOString();

  res.json(luggagePricings[index]);
};

// 批量挂起
export const batchSuspend = (req: Request, res: Response) => {
  const { ids } = req.body;

  if (!Array.isArray(ids) || ids.length === 0) {
    return res.status(400).json({ message: '请提供要挂起的ID列表' });
  }

  const updatedItems = luggagePricings.filter((item) => ids.includes(item.id));

  updatedItems.forEach((item) => {
    item.status = PriceStatus.SUSPENDED;
    item.updatedAt = new Date().toISOString();
  });

  res.json({ message: `成功挂起 ${updatedItems.length} 条记录` });
};

// 批量删除
export const batchDelete = (req: Request, res: Response) => {
  const { ids } = req.body;

  if (!Array.isArray(ids) || ids.length === 0) {
    return res.status(400).json({ message: '请提供要删除的ID列表' });
  }

  const updatedItems = luggagePricings.filter((item) => ids.includes(item.id));

  updatedItems.forEach((item) => {
    item.status = PriceStatus.DELETED;
    item.updatedAt = new Date().toISOString();
  });

  res.json({ message: `成功删除 ${updatedItems.length} 条记录` });
};

// 校验行李报价（检查是否有冲突）
export const validateLuggagePricing = (req: Request, res: Response) => {
  const validationData: ValidationRequest = req.body;

  // 查找冲突的价格政策
  const conflicts = luggagePricings.filter((item) => {
    // 如果是编辑模式，排除当前正在编辑的记录
    if (validationData.currentId && item.id === validationData.currentId) {
      return false;
    }

    // 检查关键参数是否匹配
    return (
      item.tripType === validationData.tripType &&
      item.airline.toUpperCase() === validationData.airline.toUpperCase() &&
      item.supplier === validationData.supplier &&
      item.cabin === validationData.cabin &&
      item.departure.toUpperCase() === validationData.departure.toUpperCase() &&
      item.arrival.toUpperCase() === validationData.arrival.toUpperCase() &&
      item.transit === validationData.transit &&
      // 检查日期是否有重叠
      !(
        validationData.saleEndDate < item.saleStartDate ||
        validationData.saleStartDate > item.saleEndDate
      ) &&
      !(
        validationData.travelEndDate < item.travelStartDate ||
        validationData.travelStartDate > item.travelEndDate
      )
    );
  });

  if (conflicts.length > 0) {
    const response: ValidationResponse = {
      isValid: false,
      conflicts: conflicts.map((item) => item.id),
      message: '价格库中存在相同的价格，请人工核实',
    };
    return res.json(response);
  }

  const response: ValidationResponse = {
    isValid: true,
    message: '校验通过',
  };

  res.json(response);
};

// 复制行李报价
export const copyLuggagePricing = (req: Request, res: Response) => {
  const { id } = req.params;
  const original = luggagePricings.find((item) => item.id === id);

  if (!original) {
    return res.status(404).json({ message: '未找到该行李报价' });
  }

  // 创建副本
  const copy: LuggagePricing = {
    ...original,
    id: `${Date.now()}`, // 生成新ID
    pricePolicy: `${original.pricePolicy}-副本`,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  };

  luggagePricings.push(copy);

  res.status(201).json(copy);
};
