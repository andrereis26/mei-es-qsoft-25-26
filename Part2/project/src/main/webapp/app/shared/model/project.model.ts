import dayjs from 'dayjs';
import { IUser } from 'app/shared/model/user.model';

export interface IProject {
  id?: number;
  publicId?: string;
  name?: string;
  deadline?: dayjs.Dayjs;
  budget?: number;
  hourlyRate?: number;
  totalEstimatedHours?: number;
  totalWorkedHours?: number;
  manager?: IUser;
}

export const defaultValue: Readonly<IProject> = {};
