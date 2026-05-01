import dayjs from 'dayjs';
import { IUser } from 'app/shared/model/user.model';
import { ITask } from 'app/shared/model/task.model';

export interface IWorkLog {
  id?: number;
  publicId?: string;
  date?: dayjs.Dayjs;
  hoursWorked?: number;
  employee?: IUser;
  task?: ITask;
}

export const defaultValue: Readonly<IWorkLog> = {};
