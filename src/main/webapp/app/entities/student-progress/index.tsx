import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import StudentProgress from './student-progress';
import StudentProgressDetail from './student-progress-detail';
import StudentProgressUpdate from './student-progress-update';
import StudentProgressDeleteDialog from './student-progress-delete-dialog';

const StudentProgressRoutes = () => (
  <ErrorBoundaryRoutes>
    <Route index element={<StudentProgress />} />
    <Route path="new" element={<StudentProgressUpdate />} />
    <Route path=":id">
      <Route index element={<StudentProgressDetail />} />
      <Route path="edit" element={<StudentProgressUpdate />} />
      <Route path="delete" element={<StudentProgressDeleteDialog />} />
    </Route>
  </ErrorBoundaryRoutes>
);

export default StudentProgressRoutes;
