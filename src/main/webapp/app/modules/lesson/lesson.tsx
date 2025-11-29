import React, { useEffect, useState, useRef } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import axios from 'axios';
import { Container, Row, Col, Button, Progress, Card, CardBody } from 'reactstrap';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faCheck, faTimes } from '@fortawesome/free-solid-svg-icons';

import './lesson.scss';

export const Lesson = () => {
  const { skillId } = useParams();
  const navigate = useNavigate();

  const [questions, setQuestions] = useState([]);
  const [currentQuestionIndex, setCurrentQuestionIndex] = useState(0);
  const [selectedOption, setSelectedOption] = useState(null);
  const [userAnswer, setUserAnswer] = useState('');
  const [feedback, setFeedback] = useState(null); // 'correct' | 'incorrect' | null
  const [loading, setLoading] = useState(true);
  const [completed, setCompleted] = useState(false);
  const [timer, setTimer] = useState(null);

  useEffect(() => {
    fetchLessonData();
    return () => {
      if (timer) clearTimeout(timer);
    };
  }, [skillId]);

  // Shuffle array helper
  const shuffle = array => {
    let currentIndex = array.length,
      randomIndex;
    while (currentIndex !== 0) {
      randomIndex = Math.floor(Math.random() * currentIndex);
      currentIndex--;
      [array[currentIndex], array[randomIndex]] = [array[randomIndex], array[currentIndex]];
    }
    return array;
  };

  const fetchLessonData = async () => {
    try {
      const lessonsRes = await axios.get(`/api/lessons?skillId.equals=${skillId}`);
      const lessons = lessonsRes.data;

      if (lessons.length > 0) {
        const firstLesson = lessons[0];
        const questionsRes = await axios.get(`/api/questions?lessonId.equals=${firstLesson.id}`);
        const questionsData = questionsRes.data;

        for (const q of questionsData) {
          if (q.type === 'MULTIPLE_CHOICE') {
            const optionsRes = await axios.get(`/api/options?questionId.equals=${q.id}`);
            q.options = shuffle(optionsRes.data);
          }
        }

        setQuestions(questionsData);
      }
      setLoading(false);
    } catch (error) {
      console.error('Error loading lesson', error);
      setLoading(false);
    }
  };

  const handleOptionClick = option => {
    if (feedback) return; // Prevent clicking if already checked
    setSelectedOption(option);
    checkAnswer(option);
  };

  const checkAnswer = option => {
    const currentQuestion = questions[currentQuestionIndex];
    let isCorrect = false;

    if (currentQuestion.type === 'MULTIPLE_CHOICE') {
      if (option && option.isCorrect) {
        isCorrect = true;
      }
    }

    setFeedback(isCorrect ? 'correct' : 'incorrect');

    // Auto-advance after 5 seconds
    const newTimer = setTimeout(() => {
      handleContinue();
    }, 5000);
    setTimer(newTimer);
  };

  const handleContinue = () => {
    if (timer) clearTimeout(timer);
    setTimer(null);

    setQuestions(prevQuestions => {
      // Accessing state inside timeout closure needs care, but functional update of index is safer
      // However, we need 'questions' length. 'questions' state shouldn't change, so it's fine.
      // But 'currentQuestionIndex' changes.
      return prevQuestions;
    });

    setCurrentQuestionIndex(prevIndex => {
      if (prevIndex < questions.length - 1) {
        setFeedback(null);
        setSelectedOption(null);
        setUserAnswer('');
        return prevIndex + 1;
      } else {
        setCompleted(true);
        return prevIndex;
      }
    });

    // We need to reset feedback/options.
    // Since we are inside a callback (possibly from setTimeout), we should ensure these run.
    setFeedback(null);
    setSelectedOption(null);
    setUserAnswer('');
  };

  if (loading) return <div className="text-center mt-5">Loading...</div>;
  if (questions.length === 0) return <div className="text-center mt-5">No questions found for this skill.</div>;
  if (completed) {
    return (
      <Container className="text-center mt-5">
        <h1 className="text-warning mb-4">Lesson Complete!</h1>
        <div className="mb-4">
          <FontAwesomeIcon icon={faCheck} size="5x" className="text-success" />
        </div>
        <Button color="primary" size="lg" onClick={() => navigate('/')}>
          Continue
        </Button>
      </Container>
    );
  }

  const currentQuestion = questions[currentQuestionIndex];
  const progress = (currentQuestionIndex / questions.length) * 100;

  return (
    <div className="lesson-container">
      <Container>
        <div className="d-flex align-items-center py-4">
          <Button close onClick={() => navigate('/')} />
          <Progress value={progress} className="w-100 mx-3" color="success" style={{ height: '15px' }} />
        </div>

        <Row className="justify-content-center mt-4">
          <Col md="8">
            <h2 className="text-center mb-5">{currentQuestion.text}</h2>

            {currentQuestion.type === 'MULTIPLE_CHOICE' && (
              <Row>
                {currentQuestion.options &&
                  currentQuestion.options.map(option => (
                    <Col md="6" key={option.id} className="mb-3">
                      <Card
                        className={`option-card ${selectedOption?.id === option.id ? 'selected' : ''}`}
                        onClick={() => handleOptionClick(option)}
                        style={{ cursor: 'pointer', border: selectedOption?.id === option.id ? '2px solid #1CB0F6' : '1px solid #e5e5e5' }}
                      >
                        <CardBody className="text-center p-4">
                          <h5>{option.text}</h5>
                        </CardBody>
                      </Card>
                    </Col>
                  ))}
              </Row>
            )}
          </Col>
        </Row>
      </Container>

      <div
        className={`feedback-footer fixed-bottom p-4 ${feedback === 'correct' ? 'bg-success-light' : feedback === 'incorrect' ? 'bg-danger-light' : 'bg-light'}`}
        style={{
          borderTop: '2px solid #e5e5e5',
          backgroundColor: feedback === 'correct' ? '#d7ffb8' : feedback === 'incorrect' ? '#ffdfe0' : '#fff',
        }}
      >
        <Container>
          <Row className="align-items-center">
            <Col>
              {feedback === 'correct' && (
                <div className="d-flex align-items-center text-success">
                  <div
                    className="rounded-circle bg-white d-flex align-items-center justify-content-center me-3"
                    style={{ width: 50, height: 50 }}
                  >
                    <FontAwesomeIcon icon={faCheck} size="2x" />
                  </div>
                  <div>
                    <h3 className="m-0">Correct!</h3>
                    <small>Next question in 5 seconds...</small>
                  </div>
                </div>
              )}
              {feedback === 'incorrect' && (
                <div className="d-flex align-items-center text-danger">
                  <div
                    className="rounded-circle bg-white d-flex align-items-center justify-content-center me-3"
                    style={{ width: 50, height: 50 }}
                  >
                    <FontAwesomeIcon icon={faTimes} size="2x" />
                  </div>
                  <div>
                    <h3 className="m-0">Incorrect</h3>
                    <p className="m-0">
                      Correct answer:{' '}
                      {currentQuestion.type === 'TRANSLATE'
                        ? currentQuestion.correctAnswer
                        : currentQuestion.options.find(o => o.isCorrect)?.text}
                    </p>
                    <small>Next question in 5 seconds...</small>
                  </div>
                </div>
              )}
            </Col>
            <Col className="text-end">
              {!feedback ? (
                <Button color="secondary" size="lg" className="px-5 rounded-pill fw-bold" disabled>
                  SELECT AN ANSWER
                </Button>
              ) : (
                <Button
                  color={feedback === 'correct' ? 'success' : 'danger'}
                  size="lg"
                  className="px-5 rounded-pill fw-bold"
                  onClick={handleContinue}
                >
                  CONTINUE
                </Button>
              )}
            </Col>
          </Row>
        </Container>
      </div>
    </div>
  );
};

export default Lesson;
