package com.pbl2.motomaster;

import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import nl.dionsegijn.konfetti.core.Party;
import nl.dionsegijn.konfetti.core.PartyFactory;
import nl.dionsegijn.konfetti.core.Position;
import nl.dionsegijn.konfetti.core.emitter.Emitter;
import nl.dionsegijn.konfetti.core.emitter.EmitterConfig;
import nl.dionsegijn.konfetti.core.models.Shape;
import nl.dionsegijn.konfetti.core.models.Size;
import nl.dionsegijn.konfetti.xml.KonfettiView;

public class MainActivity extends AppCompatActivity {

    private TextView introText, introSubText, scoreText, questionText, progressText, timerText;
    private ImageView introImage, questionImage, answerMark;
    private Button btnStart, btnA, btnB, btnC, btnD, btnRestart, btnSkip, btnPrevious;
    private ProgressBar progressBar;
    private KonfettiView konfettiView;
    private LinearLayout statusLayout;

    private int score = 0;
    private int currentQuestion = 0;
    private List<Question> questionList;
    private String[] answers;
    private CountDownTimer countDownTimer;
    private long timeLeftMillis = 60000; // 1 minute

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Find views
        introText = findViewById(R.id.introText);
        introSubText = findViewById(R.id.introSubText);
        introImage = findViewById(R.id.introImage);
        btnStart = findViewById(R.id.btnStart);

        scoreText = findViewById(R.id.scoreText);
        questionText = findViewById(R.id.questionText);
        questionImage = findViewById(R.id.questionImage);
        answerMark = findViewById(R.id.answerMark);
        progressBar = findViewById(R.id.progressBar);
        progressText = findViewById(R.id.progressText);
        konfettiView = findViewById(R.id.konfettiView);
        statusLayout = findViewById(R.id.statusLayout);
        btnA = findViewById(R.id.btnA);
        btnB = findViewById(R.id.btnB);
        btnC = findViewById(R.id.btnC);
        btnD = findViewById(R.id.btnD);
        btnRestart = findViewById(R.id.btnRestart);
        btnSkip = findViewById(R.id.btnSkip);
        btnPrevious = findViewById(R.id.btnPrevious);

        // Timer text
        timerText = new TextView(this);
        timerText.setTextSize(18f);
        timerText.setTextColor(Color.RED);
        ((LinearLayout) findViewById(R.id.questionCard)).addView(timerText, 0);

        setupQuestions();
        animateIntro();

        // Button listeners
        btnStart.setOnClickListener(v -> {
            bounceButton(btnStart);
            startQuiz();
        });
        btnRestart.setOnClickListener(v -> restartQuiz());
        btnSkip.setOnClickListener(v -> skipQuestion());
        btnPrevious.setOnClickListener(v -> goPrevious());
    }

    private void animateIntro() {
        introImage.setScaleX(0f);
        introImage.setScaleY(0f);
        introImage.animate().scaleX(1f).scaleY(1f).setDuration(1000).setStartDelay(200).start();

        introText.setAlpha(0f);
        introSubText.setAlpha(0f);
        btnStart.setAlpha(0f);

        introText.animate().alpha(1f).setDuration(1200).setStartDelay(500).start();
        introSubText.animate().alpha(1f).setDuration(1200).setStartDelay(700).start();
        btnStart.animate().alpha(1f).setDuration(1200).setStartDelay(900).start();
    }

    private void bounceButton(Button button) {
        button.animate().scaleX(1.1f).scaleY(1.1f).setDuration(150)
                .withEndAction(() -> button.animate().scaleX(1f).scaleY(1f)
                        .setDuration(150).setInterpolator(new BounceInterpolator()).start())
                .start();
    }

    private void setupQuestions() {
        questionList = new ArrayList<>();

        questionList.add(new Question("Which part filters the air going into the engine?",
                "Air Filter", "Fuel Tank", "Carburetor", "Throttle",
                "Air Filter", R.drawable.airfilter));

        questionList.add(new Question("What supplies power to start the motorbike?",
                "Throttle", "Battery", "Oil Filling", "Toolkit",
                "Battery", R.drawable.battery));

        questionList.add(new Question("Which part controls the fuel mixture?",
                "Clutch", "Carburetor", "Muffler", "Spark Plug",
                "Carburetor", R.drawable.carburetor));

        questionList.add(new Question("Which part connects the engine to the gearbox?",
                "Toolkit", "Spark Plug", "Fuel Tank", "Clutch",
                "Clutch", R.drawable.clutch));

        questionList.add(new Question("Which part stores fuel for the bike?",
                "Air Filter", "Oil Filling", "Fuel Tank", "Battery",
                "Fuel Tank", R.drawable.fueltank));

        questionList.add(new Question("Which part releases engine exhaust gases?",
                "Battery", "Spark Plug", "Muffler", "Throttle",
                "Muffler", R.drawable.muffler));

        questionList.add(new Question("Which part is used to add engine oil?",
                "Carburetor", "Oil Filling", "Battery", "Throttle",
                "Oil Filling", R.drawable.oilfilling));

        questionList.add(new Question("Which part ignites the fuel-air mixture?",
                "Toolkit", "Clutch", "Fuel Tank", "Spark Plug",
                "Spark Plug", R.drawable.sparkplug));

        questionList.add(new Question("Which part increases or decreases engine speed?",
                "Muffler", "Air Filter", "Throttle", "Oil Filling",
                "Throttle", R.drawable.throttle));

        questionList.add(new Question("Which tool helps with motorcycle maintenance?",
                "Battery", "Toolkit", "Clutch", "Spark Plug",
                "Toolkit", R.drawable.toolkit));
    }

    private void startQuiz() {
        introText.setVisibility(View.GONE);
        introSubText.setVisibility(View.GONE);
        introImage.setVisibility(View.GONE);
        btnStart.setVisibility(View.GONE);

        scoreText.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);
        progressText.setVisibility(View.VISIBLE);
        findViewById(R.id.questionCard).setVisibility(View.VISIBLE);
        findViewById(R.id.answersLayout).setVisibility(View.VISIBLE);
        btnSkip.setVisibility(View.VISIBLE);
        btnPrevious.setVisibility(View.VISIBLE);

        score = 0;
        currentQuestion = 0;
        answers = new String[questionList.size()];
        progressBar.setProgress(0);

        setupStatusIndicators();
        loadQuestion();
        startTimer();
    }

    private void setupStatusIndicators() {
        statusLayout.removeAllViews();
        for (int i = 0; i < questionList.size(); i++) {
            View dot = new View(this);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(40, 40);
            params.setMargins(8, 0, 8, 0);
            dot.setLayoutParams(params);
            dot.setBackgroundColor(Color.BLACK);
            statusLayout.addView(dot);
        }
    }

    private void updateStatusIndicators() {
        for (int i = 0; i < questionList.size(); i++) {
            View dot = statusLayout.getChildAt(i);
            if (answers[i] == null) {
                dot.setBackgroundColor(Color.BLACK);
            } else if (answers[i].equals("SKIPPED")) {
                dot.setBackgroundColor(Color.RED);
            } else {
                dot.setBackgroundColor(Color.GREEN);
            }
        }
    }

    private void loadQuestion() {
        if (currentQuestion < 0) currentQuestion = 0;
        if (currentQuestion >= questionList.size()) {
            showFinalScore();
            return;
        }

        Question q = questionList.get(currentQuestion);
        questionText.setText(q.getQuestion());
        questionImage.setImageResource(q.getImageRes());

        btnA.setText(q.getOptionA());
        btnB.setText(q.getOptionB());
        btnC.setText(q.getOptionC());
        btnD.setText(q.getOptionD());

        btnA.setBackgroundColor(Color.parseColor("#A52A2A"));

        progressBar.setProgress(currentQuestion + 1);
        progressText.setText("Question " + (currentQuestion + 1) + " of " + questionList.size());

        answerMark.setVisibility(View.GONE);

        boolean alreadyAnswered = answers[currentQuestion] != null && !answers[currentQuestion].equals("SKIPPED");
        btnA.setEnabled(!alreadyAnswered);
        btnB.setEnabled(!alreadyAnswered);
        btnC.setEnabled(!alreadyAnswered);
        btnD.setEnabled(!alreadyAnswered);

        View.OnClickListener listener = v -> checkAnswer(((Button) v).getText().toString());
        btnA.setOnClickListener(listener);
        btnB.setOnClickListener(listener);
        btnC.setOnClickListener(listener);
        btnD.setOnClickListener(listener);

        updateStatusIndicators();
    }

    private void checkAnswer(String answer) {
        Question q = questionList.get(currentQuestion);
        btnA.setEnabled(false);
        btnB.setEnabled(false);
        btnC.setEnabled(false);
        btnD.setEnabled(false);

        boolean isCorrect = answer.equals(q.getCorrectAnswer());
        answers[currentQuestion] = answer;



        answerMark.setImageResource(isCorrect ? R.drawable.check_mark : R.drawable.cross_mark);
        answerMark.setAlpha(0f);
        answerMark.setVisibility(View.VISIBLE);
        answerMark.animate().alpha(1f).setDuration(400).start();

        playSound(isCorrect);

        Snackbar.make(findViewById(R.id.answersLayout),
                isCorrect ? "Correct!" : "Incorrect!",
                Snackbar.LENGTH_SHORT).show();

        if (isCorrect) score++;
        scoreText.setText("Score: " + score);

        updateStatusIndicators();

        new Handler().postDelayed(() -> {
            answerMark.animate().alpha(0f).setDuration(300).withEndAction(() -> {
                answerMark.setVisibility(View.GONE);
                currentQuestion++;
                loadQuestion();
            }).start();
        }, 800);
    }

    private void skipQuestion() {
        if (answers[currentQuestion] == null) {
            answers[currentQuestion] = "SKIPPED";
            updateStatusIndicators();
        }
        currentQuestion++;
        loadQuestion();
    }

    private void goPrevious() {
        currentQuestion--;
        loadQuestion();
    }

    private void playSound(boolean isCorrect) {
        int soundRes = isCorrect ? R.raw.correct : R.raw.wrong;
        MediaPlayer mp = MediaPlayer.create(this, soundRes);
        if (mp != null) {
            mp.setOnCompletionListener(MediaPlayer::release);
            mp.start();
        }
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(timeLeftMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftMillis = millisUntilFinished;
                long seconds = millisUntilFinished / 1000;
                timerText.setText("⏰ Time Left: " + seconds + "s");
            }

            @Override
            public void onFinish() {
                timerText.setText("⏰ Time's Up!");
                showFinalScore();
            }
        }.start();
    }

    private void showFinalScore() {
        if (countDownTimer != null) countDownTimer.cancel();

        scoreText.setText("Final Score: " + score + "/" + questionList.size());
        findViewById(R.id.answersLayout).setVisibility(View.GONE);
        findViewById(R.id.questionCard).setVisibility(View.GONE);
        progressText.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
        btnSkip.setVisibility(View.GONE);
        btnPrevious.setVisibility(View.GONE);
        btnRestart.setVisibility(View.VISIBLE);

        // Correct Emitter usage
        EmitterConfig emitterConfig = new Emitter(5, TimeUnit.SECONDS).perSecond(100);

        Party party = new PartyFactory(emitterConfig)
                .spread(360)
                .shapes(Arrays.asList(Shape.Circle.INSTANCE, Shape.Square.INSTANCE))
                .sizes(Arrays.asList(new Size(8, 5f, 5f)))
                .position(new Position.Relative(0.5, 0.0))
                .colors(Arrays.asList(0xFFF44336, 0xFF4CAF50, 0xFF2196F3))
                .build();

        konfettiView.start(party);
    }

    private void restartQuiz() {
        if (countDownTimer != null) countDownTimer.cancel();
        btnRestart.setVisibility(View.GONE);
        konfettiView.reset();
        timeLeftMillis = 60000;
        startQuiz();
    }

    // Question model
    static class Question {
        private final String question, optionA, optionB, optionC, optionD, correctAnswer;
        private final int imageRes;

        public Question(String question, String optionA, String optionB, String optionC,
                        String optionD, String correctAnswer, int imageRes) {
            this.question = question;
            this.optionA = optionA;
            this.optionB = optionB;
            this.optionC = optionC;
            this.optionD = optionD;
            this.correctAnswer = correctAnswer;
            this.imageRes = imageRes;
        }

        public String getQuestion() { return question; }
        public String getOptionA() { return optionA; }
        public String getOptionB() { return optionB; }
        public String getOptionC() { return optionC; }
        public String getOptionD() { return optionD; }
        public String getCorrectAnswer() { return correctAnswer; }
        public int getImageRes() { return imageRes; }
    }
}

