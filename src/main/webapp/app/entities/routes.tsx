import React from 'react';
import { Route } from 'react-router';

import ErrorBoundaryRoutes from 'app/shared/error/error-boundary-routes';

import Course from './course';
import Skill from './skill';
import Lesson from './lesson';
import Question from './question';
import Option from './option';
import StudentProgress from './student-progress';
/* jhipster-needle-add-route-import - JHipster will add routes here */

export default () => {
  return (
    <div>
      <ErrorBoundaryRoutes>
        {/* prettier-ignore */}
        <Route path="course/*" element={<Course />} />
        <Route path="skill/*" element={<Skill />} />
        <Route path="lesson/*" element={<Lesson />} />
        <Route path="question/*" element={<Question />} />
        <Route path="option/*" element={<Option />} />
        <Route path="student-progress/*" element={<StudentProgress />} />
        {/* jhipster-needle-add-route-path - JHipster will add routes here */}
      </ErrorBoundaryRoutes>
    </div>
  );
};
