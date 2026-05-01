import dayjs from 'dayjs';
import { IReport } from 'app/shared/model/report.model';

export interface IReportComment {
  id?: number;
  timestamp?: dayjs.Dayjs;
  text?: string;
  report?: IReport | null;
}

export const defaultValue: Readonly<IReportComment> = {};
