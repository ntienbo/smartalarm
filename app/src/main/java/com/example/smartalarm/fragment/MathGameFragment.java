package com.example.smartalarm.fragment;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.example.smartalarm.R;
import com.example.smartalarm.utils.MathGameGenerator;

public class MathGameFragment extends Fragment {

    private TextView tvMathProblem;
    private EditText etAnswer;
    private Button btnSubmitAnswer;
    private TextView tvFeedback;
    private TextView tvAttempts;

    private MathGameGenerator mathGameGenerator;
    private int attempts = 0;
    private static final int MAX_ATTEMPTS = 3;

    private OnGameCompleteListener gameCompleteListener;

    public interface OnGameCompleteListener {
        void onGameComplete();
    }

    public void setOnGameCompleteListener(OnGameCompleteListener listener) {
        this.gameCompleteListener = listener;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mathGameGenerator = new MathGameGenerator();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_math_game, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews(view);
        setupListeners();
        generateNewProblem();
    }

    private void initViews(View view) {
        tvMathProblem = view.findViewById(R.id.tv_math_problem);
        etAnswer = view.findViewById(R.id.et_answer);
        btnSubmitAnswer = view.findViewById(R.id.btn_submit_answer);
        tvFeedback = view.findViewById(R.id.tv_feedback);
        tvAttempts = view.findViewById(R.id.tv_attempts);
    }

    private void setupListeners() {
        btnSubmitAnswer.setOnClickListener(v -> {
            checkAnswer();
        });

        etAnswer.setOnEditorActionListener((v, actionId, event) -> {
            checkAnswer();
            return true;
        });
    }

    private void generateNewProblem() {
        mathGameGenerator.generateProblem();
        tvMathProblem.setText(mathGameGenerator.getProblemText());
        etAnswer.setText("");
        etAnswer.requestFocus();

        updateAttemptsDisplay();
    }

    private void checkAnswer() {
        String answerText = etAnswer.getText().toString().trim();

        if (answerText.isEmpty()) {
            showFeedback("Vui lòng nhập đáp án!", false);
            return;
        }

        try {
            int userAnswer = Integer.parseInt(answerText);
            boolean isCorrect = mathGameGenerator.checkAnswer(userAnswer);

            if (isCorrect) {
                showFeedback("Chính xác! Báo thức đã tắt.", true);

                // Delay một chút trước khi hoàn thành
                new android.os.Handler().postDelayed(() -> {
                    if (gameCompleteListener != null) {
                        gameCompleteListener.onGameComplete();
                    }
                }, 1500);

            } else {
                attempts++;

                if (attempts >= MAX_ATTEMPTS) {
                    showFeedback("Quá số lần thử! Tạo bài toán mới...", false);

                    // Reset và tạo bài toán mới
                    new android.os.Handler().postDelayed(() -> {
                        attempts = 0;
                        generateNewProblem();
                        tvFeedback.setVisibility(View.GONE);
                    }, 2000);

                } else {
                    String feedback = "Sai rồi! Còn " + (MAX_ATTEMPTS - attempts) + " lần thử.";
                    showFeedback(feedback, false);
                    etAnswer.setText("");
                    etAnswer.requestFocus();
                }

                updateAttemptsDisplay();
            }

        } catch (NumberFormatException e) {
            showFeedback("Vui lòng nhập một số hợp lệ!", false);
        }
    }

    private void showFeedback(String message, boolean isSuccess) {
        tvFeedback.setText(message);
        tvFeedback.setTextColor(getResources().getColor(
                isSuccess ? R.color.alarm_active : R.color.error));
        tvFeedback.setVisibility(View.VISIBLE);

        if (!isSuccess) {
            // Ẩn feedback sau 3 giây
            new android.os.Handler().postDelayed(() -> {
                if (tvFeedback != null) {
                    tvFeedback.setVisibility(View.GONE);
                }
            }, 3000);
        }
    }

    private void updateAttemptsDisplay() {
        tvAttempts.setText("Lần thử: " + attempts + "/" + MAX_ATTEMPTS);
    }
}
