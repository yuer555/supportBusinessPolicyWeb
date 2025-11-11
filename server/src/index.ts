import express, { Request, Response } from 'express';
import cors from 'cors';
import dotenv from 'dotenv';
import luggageRoutes from './routes/luggage';

dotenv.config();

const app = express();
const PORT = process.env.PORT || 3000;

app.use(cors());
app.use(express.json());

// 健康检查
app.get('/api/health', (req: Request, res: Response) => {
  res.json({ status: 'ok', message: 'Server is running' });
});

// 行李报价路由
app.use('/api', luggageRoutes);

app.listen(PORT, () => {
  console.log(`Server is running on port ${PORT}`);
});
