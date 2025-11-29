import './home.scss';

import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Row, Col, Container } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faStar } from '@fortawesome/free-solid-svg-icons';
import axios from 'axios';

import { useAppSelector } from 'app/config/store';

export const Home = () => {
  const account = useAppSelector(state => state.authentication.account);
  const [skills, setSkills] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (account?.login) {
      fetchSkills();
    }
  }, [account]);

  const fetchSkills = async () => {
    try {
      // Fetch skills (assuming we want all skills for the default course for now)
      // Ideally we should fetch the user's current course first
      const res = await axios.get('/api/skills');
      setSkills(res.data);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching skills', error);
      setLoading(false);
    }
  };

  if (!account?.login) {
    return (
      <div className="landing-page text-center mt-5">
        <h1 className="display-3 fw-bold text-success mb-4">Learn English for Free</h1>
        <p className="lead mb-5">The fun, effective, and free way to learn a language.</p>
        <Link to="/login" className="btn btn-success btn-lg px-5 py-3 fw-bold rounded-pill mx-2">
          GET STARTED
        </Link>
        <Link to="/login" className="btn btn-outline-secondary btn-lg px-5 py-3 fw-bold rounded-pill mx-2">
          I ALREADY HAVE AN ACCOUNT
        </Link>
      </div>
    );
  }

  return (
    <div className="home-container">
      <Container>
        <Row className="justify-content-center">
          <Col md="8" lg="6">
            <div className="skill-tree text-center mt-4">
              {skills.map((skill, index) => (
                <div key={skill.id} className="skill-unit mb-5">
                  <div className="skill-icon-wrapper mx-auto mb-3 position-relative">
                    <div
                      className="skill-icon d-flex align-items-center justify-content-center rounded-circle mx-auto"
                      style={{
                        backgroundColor: skill.color || '#58CC02',
                        width: '100px',
                        height: '100px',
                        cursor: 'pointer',
                        boxShadow: '0 8px 0 rgba(0,0,0,0.2)',
                      }}
                    >
                      <FontAwesomeIcon icon={faStar} size="3x" color="white" />
                    </div>
                  </div>
                  <h3 className="fw-bold text-secondary">{skill.title}</h3>
                  <Link to={`/learning/${skill.id}`} className="btn btn-primary btn-lg rounded-pill px-4 mt-2">
                    START
                  </Link>
                </div>
              ))}

              {skills.length === 0 && !loading && (
                <div className="text-center">
                  <p>No skills found. Please seed data.</p>
                </div>
              )}
            </div>
          </Col>
        </Row>
      </Container>
    </div>
  );
};

export default Home;
