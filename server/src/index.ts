import express, { Request, Response } from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import luggageRoutes from './routes/luggage';
import baggagePricingRoutes from './routes/baggagePricing';

dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// 健康检查
app.get('/api/health', (req: Request, res: Response) => {
  res.json({ status: 'ok', message: 'Server is running' });
});

// 行李报价路由 (旧版本)
app.use('/api', luggageRoutes);

// 行李计价路由 (新版本 - 重构)
app.use('/api', baggagePricingRoutes);

app.listen(PORT, () => {
  console.log(`Server is running on port ${PORT}`);
  console.log(`Spring Boot backend: ${process.env.SPRING_BOOT_URL || 'http://localhost:8080'}`);
});
