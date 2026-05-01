import { IUser } from 'app/shared/model/user.model';
import { IProject } from 'app/shared/model/project.model';
import { TaskStatus } from 'app/shared/model/enumerations/task-status.model';

export interface ITask {
  id?: number;
  publicId?: string;
  title?: string;
  estimatedHours?: number;
  status?: keyof typeof TaskStatus;
  totalLoggedHours?: number;
  assignedEmployee?: IUser;
  project?: IProject;
}

export const defaultValue: Readonly<ITask> = {};
