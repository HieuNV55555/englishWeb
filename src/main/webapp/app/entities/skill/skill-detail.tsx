import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row, UncontrolledTooltip } from 'reactstrap';
import { Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './skill.reducer';

export const SkillDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const skillEntity = useAppSelector(state => state.skill.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="skillDetailsHeading">
          <Translate contentKey="webDemoApp.skill.detail.title">Skill</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{skillEntity.id}</dd>
          <dt>
            <span id="title">
              <Translate contentKey="webDemoApp.skill.title">Title</Translate>
            </span>
          </dt>
          <dd>{skillEntity.title}</dd>
          <dt>
            <span id="description">
              <Translate contentKey="webDemoApp.skill.description">Description</Translate>
            </span>
          </dt>
          <dd>{skillEntity.description}</dd>
          <dt>
            <span id="icon">
              <Translate contentKey="webDemoApp.skill.icon">Icon</Translate>
            </span>
            <UncontrolledTooltip target="icon">
              <Translate contentKey="webDemoApp.skill.help.icon" />
            </UncontrolledTooltip>
          </dt>
          <dd>{skillEntity.icon}</dd>
          <dt>
            <span id="color">
              <Translate contentKey="webDemoApp.skill.color">Color</Translate>
            </span>
            <UncontrolledTooltip target="color">
              <Translate contentKey="webDemoApp.skill.help.color" />
            </UncontrolledTooltip>
          </dt>
          <dd>{skillEntity.color}</dd>
          <dt>
            <Translate contentKey="webDemoApp.skill.course">Course</Translate>
          </dt>
          <dd>{skillEntity.course ? skillEntity.course.id : ''}</dd>
        </dl>
        <Button tag={Link} to="/skill" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/skill/${skillEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default SkillDetail;
