import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row, UncontrolledTooltip } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './question.reducer';

export const QuestionDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const questionEntity = useAppSelector(state => state.question.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="questionDetailsHeading">
          <Translate contentKey="webDemoApp.question.detail.title">Question</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{questionEntity.id}</dd>
          <dt>
            <span id="text">
              <Translate contentKey="webDemoApp.question.text">Text</Translate>
            </span>
          </dt>
          <dd>{questionEntity.text}</dd>
          <dt>
            <span id="type">
              <Translate contentKey="webDemoApp.question.type">Type</Translate>
            </span>
          </dt>
          <dd>{questionEntity.type}</dd>
          <dt>
            <span id="audioUrl">
              <Translate contentKey="webDemoApp.question.audioUrl">Audio Url</Translate>
            </span>
          </dt>
          <dd>{questionEntity.audioUrl}</dd>
          <dt>
            <span id="correctAnswer">
              <Translate contentKey="webDemoApp.question.correctAnswer">Correct Answer</Translate>
            </span>
            <UncontrolledTooltip target="correctAnswer">
              <Translate contentKey="webDemoApp.question.help.correctAnswer" />
            </UncontrolledTooltip>
          </dt>
          <dd>{questionEntity.correctAnswer}</dd>
          <dt>
            <Translate contentKey="webDemoApp.question.lesson">Lesson</Translate>
          </dt>
          <dd>{questionEntity.lesson ? questionEntity.lesson.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/question" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/question/${questionEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default QuestionDetail;
