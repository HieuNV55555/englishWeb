import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './student-progress.reducer';

export const StudentProgressDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const studentProgressEntity = useAppSelector(state => state.studentProgress.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="studentProgressDetailsHeading">
          <Translate contentKey="webDemoApp.studentProgress.detail.title">StudentProgress</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{studentProgressEntity.id}</dd>
          <dt>
            <span id="isCompleted">
              <Translate contentKey="webDemoApp.studentProgress.isCompleted">Is Completed</Translate>
            </span>
          </dt>
          <dd>{studentProgressEntity.isCompleted ? 'true' : 'false'}</dd>
          <dt>
            <span id="score">
              <Translate contentKey="webDemoApp.studentProgress.score">Score</Translate>
            </span>
          </dt>
          <dd>{studentProgressEntity.score}</dd>
          <dt>
            <span id="completedAt">
              <Translate contentKey="webDemoApp.studentProgress.completedAt">Completed At</Translate>
            </span>
          </dt>
          <dd>
            {studentProgressEntity.completedAt ? (
              <TextFormat value={studentProgressEntity.completedAt} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <Translate contentKey="webDemoApp.studentProgress.user">User</Translate>
          </dt>
          <dd>{studentProgressEntity.user ? studentProgressEntity.user.login : ''}</dd>
          <dt>
            <Translate contentKey="webDemoApp.studentProgress.lesson">Lesson</Translate>
          </dt>
          <dd>{studentProgressEntity.lesson ? studentProgressEntity.lesson.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/student-progress" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/student-progress/${studentProgressEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default StudentProgressDetail;
