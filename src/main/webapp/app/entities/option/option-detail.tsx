import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './option.reducer';

export const OptionDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const optionEntity = useAppSelector(state => state.option.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="optionDetailsHeading">
          <Translate contentKey="webDemoApp.option.detail.title">Option</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{optionEntity.id}</dd>
          <dt>
            <span id="text">
              <Translate contentKey="webDemoApp.option.text">Text</Translate>
            </span>
          </dt>
          <dd>{optionEntity.text}</dd>
          <dt>
            <span id="isCorrect">
              <Translate contentKey="webDemoApp.option.isCorrect">Is Correct</Translate>
            </span>
          </dt>
          <dd>{optionEntity.isCorrect ? 'true' : 'false'}</dd>
          <dt>
            <Translate contentKey="webDemoApp.option.question">Question</Translate>
          </dt>
          <dd>{optionEntity.question ? optionEntity.question.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/option" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/option/${optionEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default OptionDetail;
