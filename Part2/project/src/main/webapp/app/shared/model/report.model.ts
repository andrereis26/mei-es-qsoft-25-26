import { IProject } from 'app/shared/model/project.model';

export interface IReport {
  id?: number;
  publicId?: string;
  totalEstimatedHours?: number;
  totalWorkedHours?: number;
  remainingBudget?: number;
  overBudget?: boolean;
  project?: IProject;
}

export const defaultValue: Readonly<IReport> = {
  overBudget: false,
};
