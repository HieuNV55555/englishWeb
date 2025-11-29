import dayjs from 'dayjs';
import { IUser } from 'app/shared/model/user.model';
import { ILesson } from 'app/shared/model/lesson.model';

export interface IStudentProgress {
  id?: number;
  isCompleted?: boolean | null;
  score?: number | null;
  completedAt?: dayjs.Dayjs | null;
  user?: IUser | null;
  lesson?: ILesson | null;
}

export const defaultValue: Readonly<IStudentProgress> = {
  isCompleted: false,
};
