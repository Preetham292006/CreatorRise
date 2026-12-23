package com.example.creatorrise.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.creatorrise.data.local.AppDatabase;
import com.example.creatorrise.data.local.dao.ChatMessageDao;
import com.example.creatorrise.data.local.dao.CoachActionPlanDao;
import com.example.creatorrise.data.local.dao.CoachConversationDao;
import com.example.creatorrise.data.local.dao.ContentPlanDao;
import com.example.creatorrise.data.local.dao.CourseDao;
import com.example.creatorrise.data.local.dao.CreatorDnaDao;
import com.example.creatorrise.data.local.dao.LessonDao;
import com.example.creatorrise.data.local.dao.LessonProgressDao;
import com.example.creatorrise.data.local.entity.ChatMessageEntity;
import com.example.creatorrise.data.local.entity.CoachActionPlanEntity;
import com.example.creatorrise.data.local.entity.CoachConversationEntity;
import com.example.creatorrise.data.local.entity.ContentPlanEntity;
import com.example.creatorrise.data.local.entity.CourseEntity;
import com.example.creatorrise.data.local.entity.CreatorDnaEntity;
import com.example.creatorrise.data.local.entity.LessonEntity;
import com.example.creatorrise.data.local.entity.LessonProgressEntity;
import com.example.creatorrise.data.remote.ApiClient;
import com.example.creatorrise.data.remote.api.AICoachApiService;
import com.example.creatorrise.data.remote.dto.ApiResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachActionPlanRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachActionPlanResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachChatRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachChatResponse;
import com.example.creatorrise.data.remote.dto.coach.CoachDiagnosticRequest;
import com.example.creatorrise.data.remote.dto.coach.CoachDiagnosticResponse;
import com.example.creatorrise.util.SessionManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;

public class AICoachRepository {

    public static final String OFFLINE_DISCLAIMER =
            "\n\n[Offline AI Coach heuristic guidance — live AI cloud server not connected]";

    public static final String ACTION_PLAN_OFFLINE_LABEL =
            "[Offline AI Coach guidance — local heuristic action plan]";

    private final ChatMessageDao chatMessageDao;
    private final CreatorDnaDao creatorDnaDao;
    private final LessonProgressDao lessonProgressDao;
    private final CoachConversationDao coachConversationDao;
    private final CoachActionPlanDao coachActionPlanDao;
    private final CourseDao courseDao;
    private final LessonDao lessonDao;
    private final ContentPlanDao contentPlanDao;
    private final SessionManager sessionManager;
    private final AICoachApiService apiService;
    private final Executor executor;
    private final Handler mainHandler;

    public interface MessagesCallback {
        void onLoaded(List<ChatMessageEntity> messages);
        default void onError(String error) {}
    }

    public interface CoachResponseCallback {
        void onResponse(ChatMessageEntity coachMessage);
        default void onError(String error) {}
    }

    public interface ConversationsCallback {
        void onLoaded(List<CoachConversationEntity> conversations);
        default void onError(String error) {}
    }

    public interface ConversationCallback {
        void onCreated(CoachConversationEntity conversation);
        default void onError(String error) {}
    }

    public interface ActionPlansCallback {
        void onLoaded(List<CoachActionPlanEntity> actionPlans);
        default void onError(String error) {}
    }

    public interface ActionPlanCallback {
        void onSuccess(CoachActionPlanEntity actionPlan);
        default void onError(String error) {}
    }

    public interface DiagnosticCallback {
        void onDiagnosticReady(CoachDiagnosticResponse diagnostic);
        default void onError(String error) {}
    }

    public interface SimpleCallback {
        void onSuccess();
        default void onError(String error) {}
    }

    public AICoachRepository(Context context) {
        this(context, new SessionManager(context));
    }

    public AICoachRepository(Context context, SessionManager sessionManager) {
        this(context, sessionManager,
                context != null ? AppDatabase.getInstance(context).chatMessageDao() : null,
                context != null ? AppDatabase.getInstance(context).creatorDnaDao() : null,
                context != null ? AppDatabase.getInstance(context).lessonProgressDao() : null,
                context != null ? AppDatabase.getInstance(context).coachConversationDao() : null,
                context != null ? AppDatabase.getInstance(context).coachActionPlanDao() : null,
                context != null ? AppDatabase.getInstance(context).courseDao() : null,
                context != null ? AppDatabase.getInstance(context).lessonDao() : null,
                context != null ? AppDatabase.getInstance(context).contentPlanDao() : null,
                context != null ? ApiClient.getAICoachApiService(context) : null,
                AppDatabase.databaseWriteExecutor);
    }

    public AICoachRepository(Context context, SessionManager sessionManager,
                             ChatMessageDao chatMessageDao, CreatorDnaDao creatorDnaDao,
                             LessonProgressDao lessonProgressDao, CoachConversationDao coachConversationDao,
                             CoachActionPlanDao coachActionPlanDao, AICoachApiService apiService) {
        this(context, sessionManager, chatMessageDao, creatorDnaDao, lessonProgressDao,
                coachConversationDao, coachActionPlanDao,
                context != null ? AppDatabase.getInstance(context).courseDao() : null,
                context != null ? AppDatabase.getInstance(context).lessonDao() : null,
                context != null ? AppDatabase.getInstance(context).contentPlanDao() : null,
                apiService, AppDatabase.databaseWriteExecutor);
    }

    public AICoachRepository(Context context, SessionManager sessionManager,
                             ChatMessageDao chatMessageDao, CreatorDnaDao creatorDnaDao,
                             LessonProgressDao lessonProgressDao, CoachConversationDao coachConversationDao,
                             CoachActionPlanDao coachActionPlanDao, AICoachApiService apiService,
                             Executor executor) {
        this(context, sessionManager, chatMessageDao, creatorDnaDao, lessonProgressDao,
                coachConversationDao, coachActionPlanDao,
                context != null ? AppDatabase.getInstance(context).courseDao() : null,
                context != null ? AppDatabase.getInstance(context).lessonDao() : null,
                context != null ? AppDatabase.getInstance(context).contentPlanDao() : null,
                apiService, executor);
    }

    public AICoachRepository(Context context, SessionManager sessionManager,
                             ChatMessageDao chatMessageDao, CreatorDnaDao creatorDnaDao,
                             LessonProgressDao lessonProgressDao, CoachConversationDao coachConversationDao,
                             CoachActionPlanDao coachActionPlanDao, CourseDao courseDao,
                             LessonDao lessonDao, ContentPlanDao contentPlanDao,
                             AICoachApiService apiService, Executor executor) {
        this.sessionManager = sessionManager;
        this.chatMessageDao = chatMessageDao;
        this.creatorDnaDao = creatorDnaDao;
        this.lessonProgressDao = lessonProgressDao;
        this.coachConversationDao = coachConversationDao;
        this.coachActionPlanDao = coachActionPlanDao;
        this.courseDao = courseDao;
        this.lessonDao = lessonDao;
        this.contentPlanDao = contentPlanDao;
        this.apiService = apiService;
        this.executor = (executor != null) ? executor : AppDatabase.databaseWriteExecutor;
        Handler h = null;
        try {
            if (Looper.getMainLooper() != null) {
                h = new Handler(Looper.getMainLooper());
            }
        } catch (Exception ignored) {}
        this.mainHandler = h;
    }

    private void postCallback(Runnable action) {
        if (mainHandler != null) {
            try {
                mainHandler.post(action);
                return;
            } catch (Exception ignored) {}
        }
        action.run();
    }

    /**
     * Resolves authenticated user ID with fail-closed security.
     * Prevents cross-user data leakage and caller-supplied ID spoofing.
     */
    public long resolveAuthenticatedUserId(long requestedUserId) {
        if (sessionManager == null) {
            return -1L;
        }
        long authUserId = sessionManager.getUserId();
        if (authUserId <= 0) {
            return -1L;
        }
        if (requestedUserId != -1L && authUserId != requestedUserId) {
            return -1L;
        }
        return authUserId;
    }

    // ==========================================
    // CONTEXT-AWARE CHAT REQUEST BUILDER
    // ==========================================

    /**
     * Builds a comprehensive context-aware CoachChatRequest payload.
     * Integrates Creator DNA, conversation history (up to 6 messages, ordered, truncated),
     * Academy context, and Content Studio context without leaking credentials/tokens.
     */
    public CoachChatRequest buildContextualChatRequest(long userId, long conversationId, String userText) {
        CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
        int completedLessons = lessonProgressDao != null ? lessonProgressDao.getTotalCompletedLessons(userId) : 0;

        CoachChatRequest request = new CoachChatRequest(
                conversationId,
                userText,
                dna != null ? dna.getExperienceLevel() : "BEGINNER",
                dna != null ? dna.getSelectedDomains() : "Content Creation",
                dna != null ? dna.getSelectedPlatforms() : "YouTube",
                dna != null ? dna.getContentLanguage() : "English",
                dna != null ? dna.getCameraComfort() : "Comfortable"
        );

        // 1. Creator DNA Context
        if (dna != null) {
            CoachChatRequest.CreatorDnaContextDto dnaDto = new CoachChatRequest.CreatorDnaContextDto();
            dnaDto.experienceLevel = dna.getExperienceLevel();
            dnaDto.primaryDomain = dna.getSelectedDomains();
            dnaDto.secondaryDomains = dna.getSecondaryDomains();
            dnaDto.platforms = dna.getSelectedPlatforms();
            dnaDto.primaryGoal = dna.getPrimaryGoal();
            dnaDto.currentEquipment = dna.getCurrentEquipment();
            dnaDto.cameraType = dna.getCameraType();
            dnaDto.micType = dna.getMicType();
            dnaDto.monthlyBudget = dna.getMonthlyBudget();
            dnaDto.contentLanguage = dna.getContentLanguage();
            dnaDto.dailyHours = dna.getDailyHours();
            dnaDto.contentFormats = dna.getContentFormats();
            dnaDto.publishingFrequency = dna.getPublishingFrequency();
            dnaDto.cameraComfort = dna.getCameraComfort();
            dnaDto.progressScore = dna.getProgressScore();
            request.setCreatorDnaContext(dnaDto);
        }

        // 2. Recent Messages Window (strictly ordered by timestamp ASC, up to 6, max 500 chars)
        List<CoachChatRequest.CoachMessageContextDto> recentList = new ArrayList<>();
        if (chatMessageDao != null) {
            List<ChatMessageEntity> allConvMessages;
            if (conversationId > 0) {
                allConvMessages = chatMessageDao.getMessagesForConversation(userId, conversationId);
            } else {
                allConvMessages = chatMessageDao.getMessagesForUser(userId);
            }
            if (allConvMessages != null && !allConvMessages.isEmpty()) {
                int start = Math.max(0, allConvMessages.size() - 6);
                for (int i = start; i < allConvMessages.size(); i++) {
                    ChatMessageEntity m = allConvMessages.get(i);
                    String text = m.getText() != null ? m.getText() : "";
                    if (text.length() > 500) {
                        text = text.substring(0, 500) + "...";
                    }
                    recentList.add(new CoachChatRequest.CoachMessageContextDto(m.getSender(), text, m.getTimestamp()));
                }
            }
        }
        request.setRecentMessages(recentList);

        // 3. Academy Context
        CoachChatRequest.AcademyContextDto academyDto = new CoachChatRequest.AcademyContextDto();
        academyDto.completedLessonsCount = completedLessons;
        if (lessonProgressDao != null) {
            try {
                List<LessonProgressEntity> recentCompleted = lessonProgressDao.getRecentCompletedLessons(userId, 3);
                if (recentCompleted != null && lessonDao != null) {
                    for (LessonProgressEntity lp : recentCompleted) {
                        LessonEntity l = lessonDao.getLessonById(lp.getLessonId());
                        if (l != null && l.getTitle() != null) {
                            academyDto.recentCompletedLessons.add(l.getTitle());
                        }
                    }
                }
            } catch (Exception ignored) {}

            try {
                LessonProgressEntity lastAccessed = lessonProgressDao.getLastAccessedLesson(userId);
                if (lastAccessed != null && courseDao != null) {
                    CourseEntity c = courseDao.getCourseById(lastAccessed.getCourseId());
                    if (c != null && c.getTitle() != null) {
                        academyDto.activeCourseTitle = c.getTitle();
                    }
                }
            } catch (Exception ignored) {}
        }
        // Requirement 2: Only report an active course when actual user progress supports it.
        // If no active course exists, leave activeCourseTitle empty ("" or null) without inventing learning activity.
        if (academyDto.activeCourseTitle == null) {
            academyDto.activeCourseTitle = "";
        }

        // Requirement 3: Include actual lesson content in AI context when the user asks about a specific lesson
        academyDto.relevantLessonContent = resolveRelevantLessonContent(userId, userText);

        request.setAcademyContext(academyDto);

        // 4. Content Studio Context
        CoachChatRequest.StudioContextDto studioDto = new CoachChatRequest.StudioContextDto();
        if (contentPlanDao != null) {
            try {
                studioDto.activePlansCount = contentPlanDao.getPlanCount(userId);
                List<ContentPlanEntity> recentPlans = contentPlanDao.getRecentPlans(userId, 3);
                if (recentPlans != null) {
                    for (ContentPlanEntity p : recentPlans) {
                        if (p.getTitle() != null && !p.getTitle().trim().isEmpty()) {
                            studioDto.recentPlanTitles.add(p.getTitle().trim());
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
        request.setStudioContext(studioDto);

        return request;
    }

    // ==========================================
    // CONVERSATION MANAGEMENT
    // ==========================================

    public void getConversations(long requestedUserId, ConversationsCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            int count = coachConversationDao.getConversationCountForUser(userId);
            if (count == 0) {
                CoachConversationEntity defaultConv = new CoachConversationEntity(
                        userId,
                        "Strategy & Growth Session",
                        "Initial calibration with AI Creator Coach",
                        System.currentTimeMillis(),
                        System.currentTimeMillis()
                );
                long newId = coachConversationDao.insertConversation(defaultConv);
                defaultConv.setId(newId);
                seedWelcomeMessage(userId, newId);
            }

            List<CoachConversationEntity> list = coachConversationDao.getConversationsForUser(userId);
            postCallback(() -> callback.onLoaded(list));
        });
    }

    public void createConversation(long requestedUserId, String title, ConversationCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            String validTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "New Coaching Session";
            long now = System.currentTimeMillis();
            CoachConversationEntity conv = new CoachConversationEntity(userId, validTitle, "", now, now);
            long id = coachConversationDao.insertConversation(conv);
            conv.setId(id);

            seedWelcomeMessage(userId, id);
            postCallback(() -> callback.onCreated(conv));
        });
    }

    public void renameConversation(long requestedUserId, long conversationId, String newTitle, SimpleCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            String title = (newTitle != null && !newTitle.trim().isEmpty()) ? newTitle.trim() : "Coaching Session";
            int updated = coachConversationDao.updateConversationTitle(conversationId, userId, title, System.currentTimeMillis());
            if (updated > 0) {
                postCallback(callback::onSuccess);
            } else {
                postCallback(() -> callback.onError("Conversation not found or unauthorized"));
            }
        });
    }

    public void deleteConversation(long requestedUserId, long conversationId, SimpleCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            int deleted = coachConversationDao.deleteConversation(conversationId, userId);
            if (deleted > 0) {
                chatMessageDao.deleteMessagesForConversation(userId, conversationId);
                postCallback(callback::onSuccess);
            } else {
                postCallback(() -> callback.onError("Conversation not found or unauthorized"));
            }
        });
    }

    // ==========================================
    // CHAT MESSAGES
    // ==========================================

    public void getMessages(long userId, MessagesCallback callback) {
        getMessages(userId, 0L, callback);
    }

    public void getMessages(long requestedUserId, long conversationId, MessagesCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            if (conversationId > 0) {
                CoachConversationEntity conv = coachConversationDao.getConversationById(conversationId, userId);
                if (conv == null) {
                    postCallback(() -> callback.onError("Conversation not found or unauthorized"));
                    return;
                }
            }

            List<ChatMessageEntity> messages;
            if (conversationId > 0) {
                int count = chatMessageDao.getMessageCountForConversation(userId, conversationId);
                if (count == 0) {
                    seedWelcomeMessage(userId, conversationId);
                }
                messages = chatMessageDao.getMessagesForConversation(userId, conversationId);
            } else {
                int count = chatMessageDao.getMessageCountForUser(userId);
                if (count == 0) {
                    seedWelcomeMessage(userId, 0L);
                }
                messages = chatMessageDao.getMessagesForUser(userId);
            }

            postCallback(() -> callback.onLoaded(messages));
        });
    }

    public void sendMessage(long userId, String userText, CoachResponseCallback callback) {
        sendMessage(userId, 0L, userText, callback);
    }

    public void sendMessage(long requestedUserId, long conversationId, String userText, CoachResponseCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            // Defend against stale or deleted conversation IDs
            if (conversationId > 0) {
                CoachConversationEntity conv = coachConversationDao.getConversationById(conversationId, userId);
                if (conv == null) {
                    postCallback(() -> callback.onError("Conversation not found or unauthorized"));
                    return;
                }
            }

            long now = System.currentTimeMillis();

            // 1. Save User Message
            ChatMessageEntity userMsg = new ChatMessageEntity(
                    userId, conversationId, "USER", userText, now, "USER_QUERY",
                    -1L, "NONE", "", "SENT"
            );
            long userMsgId = chatMessageDao.insertMessage(userMsg);
            userMsg.setId(userMsgId);

            // Update conversation updated_at
            if (conversationId > 0) {
                coachConversationDao.updateConversationTimestamp(conversationId, userId, now);
            }

            // 2. Fetch Creator Context
            CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
            int completedLessons = lessonProgressDao != null ? lessonProgressDao.getTotalCompletedLessons(userId) : 0;

            // 3. Attempt Remote Backend with rich context, or clean Offline Heuristic Fallback
            ChatMessageEntity coachMsg = null;
            if (apiService != null) {
                try {
                    CoachChatRequest request = buildContextualChatRequest(userId, conversationId, userText);
                    retrofit2.Response<ApiResponse<CoachChatResponse>> resp = apiService.sendChatMessage(request).execute();
                    if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess() && resp.body().getData() != null) {
                        CoachChatResponse chatResp = resp.body().getData();
                        coachMsg = new ChatMessageEntity(
                                userId, conversationId, "COACH", chatResp.getReply(),
                                System.currentTimeMillis(), chatResp.getContextTag(),
                                chatResp.getRecommendedCourseId(), chatResp.getActionType(),
                                chatResp.getActionPayload(), "SENT"
                        );
                    }
                } catch (Exception ignored) {
                    // Fall back cleanly to grounded offline heuristic intelligence
                }
            }

            if (coachMsg == null) {
                coachMsg = generateGroundedResponse(userId, conversationId, userText, dna, completedLessons);
            }

            long coachMsgId = chatMessageDao.insertMessage(coachMsg);
            coachMsg.setId(coachMsgId);

            ChatMessageEntity finalMsg = coachMsg;
            postCallback(() -> callback.onResponse(finalMsg));
        });
    }

    public void retryMessage(long requestedUserId, long messageId, CoachResponseCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            ChatMessageEntity targetMsg = chatMessageDao.getMessageById(messageId, userId);
            if (targetMsg == null) {
                postCallback(() -> callback.onError("Message not found or unauthorized"));
                return;
            }

            long convId = targetMsg.getConversationId();
            if (convId > 0) {
                CoachConversationEntity conv = coachConversationDao.getConversationById(convId, userId);
                if (conv == null) {
                    postCallback(() -> callback.onError("Conversation not found or unauthorized"));
                    return;
                }
            }

            // Extract original user query from DB without hardcoded fallbacks
            String queryText;
            if ("USER".equalsIgnoreCase(targetMsg.getSender())) {
                queryText = targetMsg.getText();
            } else {
                // If retrying a coach message, find the preceding user query in this conversation
                queryText = null;
                List<ChatMessageEntity> history = (convId > 0)
                        ? chatMessageDao.getMessagesForConversation(userId, convId)
                        : chatMessageDao.getMessagesForUser(userId);
                if (history != null) {
                    for (int i = history.size() - 1; i >= 0; i--) {
                        ChatMessageEntity candidate = history.get(i);
                        if ("USER".equalsIgnoreCase(candidate.getSender()) && candidate.getTimestamp() <= targetMsg.getTimestamp()) {
                            queryText = candidate.getText();
                            break;
                        }
                    }
                }
                if (queryText == null || queryText.trim().isEmpty()) {
                    queryText = targetMsg.getText();
                }
            }

            chatMessageDao.updateMessageStatus(messageId, userId, "SENDING");

            CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
            int completedLessons = lessonProgressDao != null ? lessonProgressDao.getTotalCompletedLessons(userId) : 0;

            ChatMessageEntity coachMsg = null;
            if (apiService != null) {
                try {
                    CoachChatRequest request = buildContextualChatRequest(userId, convId, queryText);
                    retrofit2.Response<ApiResponse<CoachChatResponse>> resp = apiService.sendChatMessage(request).execute();
                    if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess() && resp.body().getData() != null) {
                        CoachChatResponse chatResp = resp.body().getData();
                        coachMsg = new ChatMessageEntity(
                                userId, convId, "COACH", chatResp.getReply(),
                                System.currentTimeMillis(), chatResp.getContextTag(),
                                chatResp.getRecommendedCourseId(), chatResp.getActionType(),
                                chatResp.getActionPayload(), "SENT"
                        );
                    }
                } catch (Exception ignored) {}
            }

            if (coachMsg == null) {
                coachMsg = generateGroundedResponse(userId, convId, queryText, dna, completedLessons);
            }

            long id = chatMessageDao.insertMessage(coachMsg);
            coachMsg.setId(id);
            chatMessageDao.updateMessageStatus(messageId, userId, "SENT");

            ChatMessageEntity finalReply = coachMsg;
            postCallback(() -> callback.onResponse(finalReply));
        });
    }

    private void seedWelcomeMessage(long userId, long conversationId) {
        CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
        String niche = (dna != null && dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty())
                ? dna.getSelectedDomains() : "Content Creation";
        String gear = (dna != null && dna.getCurrentEquipment() != null && !dna.getCurrentEquipment().isEmpty())
                ? dna.getCurrentEquipment() : "Smartphone";
        String lang = (dna != null && dna.getContentLanguage() != null) ? dna.getContentLanguage().trim() : "English";

        String welcomeGreeting;
        String langNotice = "";
        if (lang.equalsIgnoreCase("Hindi")) {
            welcomeGreeting = "नमस्ते Creator! Main aapka Personal AI Creator Coach hoon.";
        } else if (lang.equalsIgnoreCase("Hinglish")) {
            welcomeGreeting = "Hey Creator! Main aapka Personal AI Creator Coach hoon. Let's build your content growth together.";
        } else if (lang.equalsIgnoreCase("Spanish")) {
            welcomeGreeting = "¡Hola Creator! Soy tu Coach Personal de IA.";
        } else if (lang.equalsIgnoreCase("English")) {
            welcomeGreeting = "👋 Welcome to your Creator Workspace! I am your Personal AI Creator Coach.";
        } else {
            // Multilingual fallback: transparent notice for unsupported languages
            langNotice = "Note: AI Coach responses are currently calibrated for English, Hindi, Hinglish, and Spanish. Responding in English to ensure guidance accuracy.\n\n";
            welcomeGreeting = "👋 Welcome to your Creator Workspace! I am your Personal AI Creator Coach.";
        }

        String welcomeText = String.format(
                "%s%s\n\n" +
                "I've calibrated your roadmap for your focus in **%s** using **%s**.\n\n" +
                "I don't just generate generic advice — I analyze your video retention drop-offs, help write high-converting hooks, guide your Academy curriculum, and structure your daily action plans.\n\n" +
                "What would you like to level up today?",
                langNotice, welcomeGreeting, niche, gear);

        ChatMessageEntity welcomeMsg = new ChatMessageEntity(
                userId, conversationId, "COACH", welcomeText, System.currentTimeMillis(),
                "WELCOME", 1L, "CONTINUE_LEARNING", "{\"courseId\":1,\"lessonId\":1}", "SENT"
        );
        chatMessageDao.insertMessage(welcomeMsg);
    }

    // ==========================================
    // DYNAMIC ACADEMY LOOKUP & LESSON CONTENT HELPERS
    // ==========================================

    private static class CourseLessonRecommendation {
        final long courseId;
        final String recommendationNotice;
        final String actionType;
        final String actionPayload;

        CourseLessonRecommendation(long courseId, String recommendationNotice, String actionType, String actionPayload) {
            this.courseId = courseId;
            this.recommendationNotice = recommendationNotice;
            this.actionType = actionType;
            this.actionPayload = actionPayload;
        }
    }

    /**
     * Dynamically queries the Room database (courseDao, lessonDao) across all 8 courses and 73 lessons.
     * If course & lesson exist, provides genuine dynamic references.
     * If not found, gracefully returns recommendedCourseId = -1L without fabricating non-existent course/lesson titles.
     */
    private CourseLessonRecommendation resolveDynamicLessonRecommendation(long preferredCourseNumber, String keyword) {
        if (courseDao == null || lessonDao == null) {
            return new CourseLessonRecommendation(-1L, "", "NONE", "");
        }

        try {
            CourseEntity matchedCourse = null;
            List<CourseEntity> allCourses = courseDao.getAllCourses();
            if (allCourses != null) {
                for (CourseEntity c : allCourses) {
                    if (c.getCourseNumber() == preferredCourseNumber) {
                        matchedCourse = c;
                        break;
                    }
                }
            }

            if (matchedCourse == null) {
                // Course not found in Room DB: return honest advice without fabricating
                return new CourseLessonRecommendation(-1L, "", "NONE", "");
            }

            LessonEntity matchedLesson = null;
            List<LessonEntity> lessons = lessonDao.getLessonsForCourse(matchedCourse.getId());
            if (lessons != null && !lessons.isEmpty()) {
                if (keyword != null && !keyword.isEmpty()) {
                    String kw = keyword.toLowerCase();
                    // Prioritize exact/partial match in lesson title first
                    for (LessonEntity l : lessons) {
                        if (l.getTitle() != null && l.getTitle().toLowerCase().contains(kw)) {
                            matchedLesson = l;
                            break;
                        }
                    }
                    // Fall back to overview if no title match
                    if (matchedLesson == null) {
                        for (LessonEntity l : lessons) {
                            if (l.getOverview() != null && l.getOverview().toLowerCase().contains(kw)) {
                                matchedLesson = l;
                                break;
                            }
                        }
                    }
                }
                if (matchedLesson == null) {
                    matchedLesson = lessons.get(0);
                }
            }

            if (matchedLesson != null) {
                String notice = String.format(
                        "\n\n👉 Recommended Academy Lesson: Course %d (%s), Lesson %d (\"%s\")",
                        matchedCourse.getCourseNumber(),
                        matchedCourse.getTitle(),
                        matchedLesson.getLessonOrder(),
                        matchedLesson.getTitle()
                );
                String payload = String.format("{\"courseId\":%d,\"lessonId\":%d}", matchedCourse.getId(), matchedLesson.getId());
                return new CourseLessonRecommendation(matchedCourse.getId(), notice, "CONTINUE_LEARNING", payload);
            }
        } catch (Exception ignored) {}

        return new CourseLessonRecommendation(-1L, "", "NONE", "");
    }

    /**
     * Resolves relevant lesson content from the Room database when the user asks about a specific
     * lesson or curriculum topic. Enforces correct course validation, authenticated user scope,
     * safe string truncation, and prevents fabricating non-existent lessons.
     */
    public CoachChatRequest.LessonContentContextDto resolveRelevantLessonContent(long userId, String query) {
        if (query == null || query.trim().isEmpty() || lessonDao == null || courseDao == null) {
            return null;
        }

        String lower = query.toLowerCase();

        // 1. Check for explicit "Course X Lesson Y" pattern, e.g. "Course 4 Lesson 5", "course 4, lesson 1"
        java.util.regex.Pattern courseLessonPattern = java.util.regex.Pattern.compile(
                "course\\s*(\\d+).*?lesson\\s*(\\d+)", java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher clMatcher = courseLessonPattern.matcher(query);
        if (clMatcher.find()) {
            try {
                int courseNum = Integer.parseInt(clMatcher.group(1));
                int lessonOrder = Integer.parseInt(clMatcher.group(2));
                CourseEntity c = findCourseByNumber(courseNum);
                if (c != null) {
                    List<LessonEntity> cLessons = lessonDao.getLessonsForCourse(c.getId());
                    if (cLessons != null) {
                        for (LessonEntity l : cLessons) {
                            if (l.getLessonOrder() == lessonOrder) {
                                return buildTruncatedLessonDto(userId, c, l);
                            }
                        }
                    }
                }
                // Explicit course/lesson specified but not found in DB: return null without fabricating
                return null;
            } catch (Exception ignored) {
                return null;
            }
        }

        // 2. Check for explicit "Lesson X" pattern without course, e.g. "tell me about lesson 5", "explain lesson 1"
        java.util.regex.Pattern lessonOnlyPattern = java.util.regex.Pattern.compile(
                "lesson\\s*(\\d+)", java.util.regex.Pattern.CASE_INSENSITIVE);
        java.util.regex.Matcher lMatcher = lessonOnlyPattern.matcher(query);
        if (lMatcher.find()) {
            try {
                int lessonOrder = Integer.parseInt(lMatcher.group(1));
                long activeCourseId = -1L;
                if (lessonProgressDao != null) {
                    LessonProgressEntity last = lessonProgressDao.getLastAccessedLesson(userId);
                    if (last != null) {
                        activeCourseId = last.getCourseId();
                    }
                }
                // If there is a genuinely recorded active course, resolve lesson within that course
                if (activeCourseId > 0) {
                    CourseEntity c = courseDao.getCourseById(activeCourseId);
                    if (c != null) {
                        List<LessonEntity> cLessons = lessonDao.getLessonsForCourse(c.getId());
                        if (cLessons != null) {
                            for (LessonEntity l : cLessons) {
                                if (l.getLessonOrder() == lessonOrder) {
                                    return buildTruncatedLessonDto(userId, c, l);
                                }
                            }
                        }
                    }
                }
                // If there is no active course, do NOT assume Course 4; return null (no lesson association)
                return null;
            } catch (Exception ignored) {
                return null;
            }
        }

        // 3. Keyword-based matching across lesson titles and overviews
        String[] keywords = new String[] {
                "strong hook", "hook", "content format", "finding content ideas", "script", "researching your audience",
                "recording", "thumbnail", "editing", "equipment", "microphone", "lighting", "monetization",
                "partner program", "sponsorship", "affiliate", "analytics", "ctr", "niche", "creator economy"
        };
        for (String kw : keywords) {
            if (lower.contains(kw)) {
                List<LessonEntity> matches = lessonDao.searchLessons(kw);
                if (matches != null && !matches.isEmpty()) {
                    LessonEntity target = matches.get(0);
                    CourseEntity c = courseDao.getCourseById(target.getCourseId());
                    if (c != null && target.getCourseId() == c.getId()) {
                        return buildTruncatedLessonDto(userId, c, target);
                    }
                }
            }
        }

        return null;
    }

    private CourseEntity findCourseByNumber(int courseNum) {
        if (courseDao == null) return null;
        List<CourseEntity> all = courseDao.getAllCourses();
        if (all != null) {
            for (CourseEntity c : all) {
                if (c.getCourseNumber() == courseNum) {
                    return c;
                }
            }
        }
        return null;
    }

    private CoachChatRequest.LessonContentContextDto buildTruncatedLessonDto(long userId, CourseEntity course, LessonEntity lesson) {
        if (course == null || lesson == null) return null;
        if (lesson.getCourseId() != course.getId()) return null;

        boolean isCompleted = false;
        if (lessonProgressDao != null) {
            try {
                LessonProgressEntity prog = lessonProgressDao.getProgress(userId, lesson.getId());
                if (prog != null && prog.isCompleted()) {
                    isCompleted = true;
                }
            } catch (Exception ignored) {}
        }

        return new CoachChatRequest.LessonContentContextDto(
                course.getId(),
                course.getTitle(),
                lesson.getId(),
                lesson.getLessonOrder(),
                lesson.getTitle(),
                truncateText(lesson.getOverview(), 300),
                truncateText(lesson.getStepByStep(), 400),
                truncateText(lesson.getPracticalExample(), 300),
                truncateText(lesson.getCommonMistakes(), 250),
                truncateText(lesson.getPracticalAssignment(), 250),
                truncateText(lesson.getQuizExplanation(), 250),
                isCompleted
        );
    }

    private static String truncateText(String text, int maxChars) {
        if (text == null) return "";
        String trimmed = text.trim();
        if (trimmed.length() <= maxChars) return trimmed;
        return trimmed.substring(0, maxChars) + "...";
    }

    // ==========================================
    // GROUNDED AI RESPONSE ENGINE (Offline Heuristics)
    // ==========================================

    public ChatMessageEntity generateGroundedResponse(long userId, long conversationId, String query,
                                                      CreatorDnaEntity dna, int completedLessons) {
        String lower = query != null ? query.toLowerCase() : "";
        long now = System.currentTimeMillis();

        String niche = (dna != null && dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty())
                ? dna.getSelectedDomains() : "Tech & Coding";
        String gear = (dna != null && dna.getCurrentEquipment() != null && !dna.getCurrentEquipment().isEmpty())
                ? dna.getCurrentEquipment() : "Smartphone";
        String platforms = (dna != null && dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty())
                ? dna.getSelectedPlatforms() : "YouTube";
        String cameraStyle = (dna != null && dna.getCameraComfort() != null)
                ? dna.getCameraComfort() : "Camera-Comfortable";
        String lang = (dna != null && dna.getContentLanguage() != null)
                ? dna.getContentLanguage().trim() : "English";
        String format = (dna != null && dna.getContentFormats() != null && !dna.getContentFormats().isEmpty())
                ? dna.getContentFormats() : "Short-form Video";

        // Multilingual Notice for unsupported languages
        String langNotice = "";
        if (!lang.equalsIgnoreCase("English") && !lang.equalsIgnoreCase("Hindi")
                && !lang.equalsIgnoreCase("Hinglish") && !lang.equalsIgnoreCase("Spanish")) {
            langNotice = "Note: AI Coach responses are currently calibrated for English, Hindi, Hinglish, and Spanish. Responding in English to ensure guidance accuracy.\n\n";
        }

        // 1. RETENTION & DROP-OFF INTENT
        if (lower.contains("retention") || lower.contains("drop") || lower.contains("watch time")
                || (lower.contains("leaving") && (lower.contains("second") || lower.contains("minute")))) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(4L, "hook");
            String advice = String.format(
                    "%s📊 **Retention Diagnostic (Creative Hypotheses):**\n\n" +
                    "Without connected platform analytics, steep drop-offs in the first 30 seconds are an observable symptom with multiple potential explanations rather than an established single diagnosis. In %s, potential contributing factors include:\n\n" +
                    "**Potential Root-Cause Hypotheses:**\n" +
                    "• *Hypothesis 1 (Packaging Gap):* A thumbnail or title promise may not be immediately reinforced in the opening 5-15 seconds, creating viewer hesitation.\n" +
                    "• *Hypothesis 2 (Pacing Drag):* Conversational pleasantries, channel logos, or pauses longer than 0.5s can prompt mobile viewers to swipe away.\n" +
                    "• *Hypothesis 3 (Audio/Energy Friction):* Low vocal presence or audio clipping in the opening seconds reduces initial viewer trust.\n\n" +
                    "**Suggested Controlled Experiments:**\n" +
                    "1. Eliminate greeting fluff on your next 3 videos: jump straight into the core question or visual intrigue.\n" +
                    "2. At second 15, introduce an unexpected re-hook or insight scheduled for later in the video.\n" +
                    "3. Compare your 30-second retention curve against your channel's 5-video baseline in native platform analytics.\n\n" +
                    "💡 *To narrow this down:* What platform and content format (%s) are you targeting? If you have your 30-second retention percentage or average percentage viewed, share them for a more calibrated assessment.%s%s",
                    langNotice, niche, platforms, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "RETENTION", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 2. REACH & VIEW VOLUME INTENT (LOW VIEWS)
        if (lower.contains("view") || lower.contains("low") || lower.contains("reach") || lower.contains("impressions")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(4L, "format");
            String advice = String.format(
                    "%s📊 **Reach & Performance Diagnostic (Creative Hypotheses):**\n\n" +
                    "Low views alone do not prove a viewer retention issue. On video platforms, audience reach depends on two distinct phases:\n" +
                    "1. **Packaging & Click-Through Rate (CTR):** Does your thumbnail and title compel cold viewers in %s to click relative to total impressions?\n" +
                    "2. **Audience Retention (Watch Time):** Once viewers click, does the content sustain their interest across the video timeline?\n\n" +
                    "**General Creative Hypotheses to Investigate (No Connected Analytics):**\n" +
                    "• *Hypothesis A (Packaging Friction):* The title or thumbnail may be too broad or lack curiosity tension for cold viewers relative to your niche.\n" +
                    "• *Hypothesis B (Audience Demand):* The topic may compete in an oversaturated search space rather than addressing specific underserved creator questions.\n" +
                    "• *Hypothesis C (Retention Drag):* If your CTR is performing at or above your personal historical baseline for %s on %s, but total views remain limited, early drop-off in minute 1 or low average percentage viewed may be restricting algorithmic distribution rather than packaging friction.\n\n" +
                    "**Suggested Controlled Experiments:**\n" +
                    "• Check your platform analytics (e.g. YouTube Studio / Meta Insights): Compare impressions, CTR, and average percentage viewed against your personal 5-to-10 video historical baseline for %s.\n" +
                    "• If your CTR lags your personal historical baseline, A/B test a revised high-contrast thumbnail and tighter title on your latest upload.\n" +
                    "• What is your specific format (%s)? Share your recent impressions, CTR, and watch time for tailored advice.%s%s",
                    langNotice, niche, format, platforms, platforms, format, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "VIEWS", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 2. HOOK & SCRIPT INTENT
        if (lower.contains("hook") || lower.contains("intro") || lower.contains("script") || lower.contains("start")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(4L, "hook");
            String advice = String.format(
                    "%s🎯 **High-Retention Hook Blueprint for %s:**\n\n" +
                    "A great hook does two things: creates a curiosity gap and promises clear resolution.\n\n" +
                    "**Try these 3 Hook Formulations:**\n" +
                    "• *The Problem Hook:* 'If you're creating %s content with %s, you're probably making this one audio mistake...'\n" +
                    "• *The Curiosity Hook:* 'Most beginners spend $500 on gear they don\\'t need. Here is the exact $0 setup I recommend.'\n" +
                    "• *The Challenge Hook:* 'Can you really get your first 1,000 subscribers without showing your face? Let's test it.'\n\n" +
                    "💡 *Pro-tip:* Since your camera style is '%s', audio carries 50%% of viewer trust.%s%s",
                    langNotice, niche, niche, gear, cameraStyle, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "HOOK", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 3. EQUIPMENT & BUDGET INTENT
        if (lower.contains("gear") || lower.contains("equipment") || lower.contains("mic")
                || lower.contains("camera") || lower.contains("phone") || lower.contains("budget")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(3L, "equipment");
            String advice = String.format(
                    "%s🎙️ **Optimized Gear Guidance (%s Setup):**\n\n" +
                    "Based on your profile, you are currently using **%s** with a monthly budget target of **$%.0f**.\n\n" +
                    "**Prioritized Upgrade Hierarchy:**\n" +
                    "1. **Audio ($15-$25):** A clip-on lavalier mic (USB-C or Lightning) positioned 6 inches below collarbone. This makes %s videos sound 10x more professional immediately.\n" +
                    "2. **Lighting ($0-$30):** Position your recording spot facing a natural window. If recording at night, a 10-inch warm ring light at 45 degrees eliminates harsh shadows.\n" +
                    "3. **Camera ($0):** Clean your lens with a microfiber cloth before every take and lock auto-exposure.%s%s",
                    langNotice, niche, gear, dna != null ? dna.getMonthlyBudget() : 0, niche, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "EQUIPMENT", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 4. MONETIZATION INTENT
        if (lower.contains("monetiz") || lower.contains("money") || lower.contains("earn")
                || lower.contains("brand") || lower.contains("sponsor") || lower.contains("revenue")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(7L, "monetization");
            String advice = String.format(
                    "%s💰 **Official Monetization Requirements & Strategy:**\n\n" +
                    "Let's distinguish verified platform criteria from earnings estimates:\n\n" +
                    "**1. YouTube Partner Program (YPP) Official Thresholds:**\n" +
                    "• 1,000 subscribers AND\n" +
                    "• Either 4,000 valid public watch hours in past 12 months, OR 10 Million public Shorts views in past 90 days.\n\n" +
                    "**2. Early Diversified Revenue (Before YPP):**\n" +
                    "• **Affiliate Marketing:** Recommend products you legitimately use in your niche using transparent affiliate links.\n" +
                    "• **Digital Resources & Workbooks:** Free value guides that establish authority and build your email list.%s%s",
                    langNotice, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "MONETIZATION", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 5. NICHE & IDEATION INTENT
        if (lower.contains("niche") || lower.contains("topic") || lower.contains("idea") || lower.contains("content")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(1L, "starting");
            String advice = String.format(
                    "%s💡 **Niche Clarity Formula for %s:**\n\n" +
                    "To dominate in %s, define your specific positioning statement:\n\n" +
                    "**'I help [Target Audience] achieve [Specific Outcome] without [Frustrating Pain Point].'**\n\n" +
                    "**3 High-Interest Video Angles to Test This Week:**\n" +
                    "1. *Beginner Guide:* 'The Complete Beginner Guide to %s in 2026'\n" +
                    "2. *Comparison:* 'Budget vs Expensive %s — Is the Premium Option Worth It?'\n" +
                    "3. *Mistakes Breakdown:* '5 Mistakes I Wish I Avoided When Starting %s'%s%s",
                    langNotice, niche, niche, niche, niche, niche, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "NICHE", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 6. ACADEMY / QUIZ EXPLANATION INTENT
        if (lower.contains("course") || lower.contains("lesson") || lower.contains("academy")
                || lower.contains("quiz") || lower.contains("learn")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(5L, "growth");
            String advice = String.format(
                    "%s🎓 **Academy Learning Roadmap:**\n\n" +
                    "You have completed **%d lessons** across the 8-Course Academy.\n\n" +
                    "**Recommended Academy Focus:**\n" +
                    "• If you're struggling with titles/thumbnails: Focus on Course 5 (*Publishing & Growth*)\n" +
                    "• If you need faster production: Study Course 4 (*Content Creation*)%s%s",
                    langNotice, completedLessons, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "ACADEMY", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // 7. CALENDAR / PLANNING INTENT
        if (lower.contains("calendar") || lower.contains("schedule") || lower.contains("plan") || lower.contains("routine")) {
            CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(5L, "publishing");
            String advice = String.format(
                    "%s📅 **Content Cadence Recommendation for %s:**\n\n" +
                    "Publishing consistency beats volume. For **%s**, we recommend:\n" +
                    "• 1 High-Quality Long-Form Video per week\n" +
                    "• 2 Repurposed Shorts/Reels extracted from the long-form video%s%s",
                    langNotice, platforms, niche, rec.recommendationNotice, OFFLINE_DISCLAIMER);
            return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                    "CALENDAR", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
        }

        // MULTILINGUAL GREETING & DEFAULT ADVICE
        String greetingIntro;
        if (lang.equalsIgnoreCase("Hindi")) {
            greetingIntro = "नमस्ते Creator! Aapke content journey ke liye personalized guidance:\n\n";
        } else if (lang.equalsIgnoreCase("Hinglish")) {
            greetingIntro = "Hey Creator! Aapke content journey ke liye personalized guidance:\n\n";
        } else if (lang.equalsIgnoreCase("Spanish")) {
            greetingIntro = "¡Hola Creator! Aquí tienes tu orientación personalizada:\n\n";
        } else {
            greetingIntro = "🚀 **Personalized Creator Direction:**\n\n";
        }

        CourseLessonRecommendation rec = resolveDynamicLessonRecommendation(1L, "starting");
        String advice = String.format(
                "%s%sYou are currently building in **%s** targeting **%s** with **%d completed academy lessons**.\n\n" +
                "**Your Next 3 High-Impact Steps:**\n" +
                "1. **Master the Hook:** Spend 30 minutes writing 3 alternate opening lines before pressing record.\n" +
                "2. **Consistency Routine:** Schedule your recording day (e.g., Saturday morning) and edit the following day.\n" +
                "3. **Progress Milestone:** Advance your Creator Progress Score by completing foundational modules.%s%s",
                langNotice, greetingIntro, niche, platforms, completedLessons, rec.recommendationNotice, OFFLINE_DISCLAIMER);
        return new ChatMessageEntity(userId, conversationId, "COACH", advice, now,
                "GENERAL", rec.courseId, rec.actionType, rec.actionPayload, "SENT");
    }

    // ==========================================
    // GROWTH DIAGNOSTIC SYSTEM (Format-Aware, No Universal Thresholds)
    // ==========================================

    public void runGrowthDiagnostic(long requestedUserId, String issueType, String metrics,
                                    DiagnosticCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
            String niche = (dna != null && dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty())
                    ? dna.getSelectedDomains() : "Tech & Coding";
            String platform = (dna != null && dna.getSelectedPlatforms() != null && !dna.getSelectedPlatforms().isEmpty())
                    ? dna.getSelectedPlatforms() : "YouTube";
            String format = (dna != null && dna.getContentFormats() != null && !dna.getContentFormats().isEmpty())
                    ? dna.getContentFormats() : "Video";
            String normIssue = (issueType != null) ? issueType.toUpperCase() : "LOW_VIEWS";

            boolean hasUserMetrics = (metrics != null && !metrics.trim().isEmpty());

            CoachDiagnosticResponse response = new CoachDiagnosticResponse();
            response.setIssueType(normIssue);
            response.setPlatform(platform);
            response.setContentFormat(format);

            if (hasUserMetrics) {
                response.setDistinguishNote(String.format(
                        "User-Reported Metrics Diagnostic: Calibrated against reported analytics relative to your %s (%s) baseline. Connected channel analytics API is offline.",
                        platform, format));
            } else {
                response.setDistinguishNote(
                        "General Creative Hypothesis: No specific analytics provided. Hypotheses are creative heuristics, not data-driven conclusions or guaranteed outcomes.");
            }

            switch (normIssue) {
                case "LOW_RETENTION":
                    response.setPrimaryBottleneck(String.format("Early Retention Drop-off on %s (%s)", platform, format));
                    response.setUnderlyingCause("Potential contributing factors (creative hypothesis): Introduction pacing, delayed value delivery, or expectation gap between initial packaging and delivery.");
                    response.setEvidenceHypotheses(Arrays.asList(
                            String.format("Hypothesis 1 (Creative Possibility): First 5-10 seconds lacks immediate visual momentum or problem clarity on %s.", platform),
                            "Hypothesis 2 (Creative Possibility): Structure delays primary payoff without intermediate tension loops or curiosity checkpoints.",
                            "Hypothesis 3 (Creative Possibility): Pacing contains pauses or verbal filler that trigger audience swipe-away."
                    ));
                    response.setExperimentSteps(Arrays.asList(
                            "Step 1: Test 3 opening variations on your next releases: question-first, result-first, and challenge-first.",
                            "Step 2: Add visual reinforcement (caption, b-roll, or graphics) at every 3-second interval in the opening 20%.",
                            "Step 3: Re-evaluate relative drop-off curve in your platform studio analytics after publishing."
                    ));
                    response.setMeasurementMethod(String.format(
                            "Compare Average Percentage Viewed (APV) and opening retention percentage of next 3 uploads against your channel's trailing 5-video baseline in %s Studio.",
                            platform));
                    response.setSuccessMetric("Statistically meaningful retention delta over baseline without relying on universal or rigid benchmark thresholds.");
                    response.setRecommendedAction("CONTINUE_LEARNING: Content Scripting & Retention module");
                    break;

                case "LOW_REACH":
                case "LOW_VIEWS":
                default:
                    response.setPrimaryBottleneck(String.format("Packaging & Click-Through Friction on %s", platform));
                    response.setUnderlyingCause(String.format("Potential contributing factors (creative hypothesis): Thumbnail focal clarity, title phrasing, or topic positioning in the %s niche.", niche));
                    response.setEvidenceHypotheses(Arrays.asList(
                            String.format("Hypothesis 1 (Creative Possibility): Packaging targets broad curiosity but lacks specific value promise for cold viewers in %s.", niche),
                            "Hypothesis 2 (Creative Possibility): Thumbnail visual text duplicates title wording instead of creating visual synergy.",
                            "Hypothesis 3 (Creative Possibility): Thumbnail focal contrast is insufficient on mobile feed dimensions."
                    ));
                    response.setExperimentSteps(Arrays.asList(
                            "Step 1: A/B test 2 contrasting thumbnail concepts focusing on high-contrast foreground subject.",
                            "Step 2: Write 5 distinct title concepts under 55 characters testing curiosity vs clear benefit.",
                            "Step 3: Monitor first 48-hour impressions and CTR relative to your last 5 published videos."
                    ));
                    response.setMeasurementMethod(String.format(
                            "Track first-48-hour Click-Through Rate and browse/search impressions relative to your typical video performance range in %s Analytics.",
                            platform));
                    response.setSuccessMetric("Statistically meaningful uplift over your personal historical median CTR and initial impression reach.");
                    response.setRecommendedAction("SAVE_IDEA: Packaging revamp for " + niche);
                    break;
            }

            postCallback(() -> callback.onDiagnosticReady(response));
        });
    }

    // ==========================================
    // ACTION PLANS MANAGEMENT & REAL AI GENERATION
    // ==========================================

    public void getActionPlans(long requestedUserId, ActionPlansCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            int count = coachActionPlanDao.getTotalCount(userId);
            if (count == 0) {
                seedDefaultActionPlans(userId);
            }

            List<CoachActionPlanEntity> plans = coachActionPlanDao.getActionPlansForUser(userId);
            postCallback(() -> callback.onLoaded(plans));
        });
    }

    /**
     * Generates a calibrated action plan, attempting remote AI generation first,
     * validating the response, de-duplicating against existing tasks by title,
     * and persisting into Room with authenticated ownership.
     */
    public void generateActionPlan(long requestedUserId, String planType, ActionPlansCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
            String niche = (dna != null && dna.getSelectedDomains() != null && !dna.getSelectedDomains().isEmpty())
                    ? dna.getSelectedDomains() : "Tech & Coding";
            float hours = dna != null ? dna.getDailyHours() : 2.0f;
            String normPlanType = (planType != null && !planType.trim().isEmpty()) ? planType.trim().toUpperCase() : "DAILY";

            List<CoachActionPlanEntity> existingPlans = coachActionPlanDao.getActionPlansForUser(userId);
            Set<String> existingTitles = new HashSet<>();
            if (existingPlans != null) {
                for (CoachActionPlanEntity p : existingPlans) {
                    if (p.getTitle() != null) {
                        existingTitles.add(p.getTitle().trim().toLowerCase());
                    }
                }
            }

            boolean remoteSuccess = false;
            long now = System.currentTimeMillis();

            if (apiService != null) {
                try {
                    CoachActionPlanRequest req = new CoachActionPlanRequest(normPlanType, hours, niche);
                    retrofit2.Response<ApiResponse<CoachActionPlanResponse>> resp = apiService.generateActionPlan(req).execute();
                    if (resp.isSuccessful() && resp.body() != null && resp.body().isSuccess() && resp.body().getData() != null) {
                        CoachActionPlanResponse data = resp.body().getData();
                        if (data.getTasks() != null && !data.getTasks().isEmpty()) {
                            for (CoachActionPlanResponse.CoachTaskDto t : data.getTasks()) {
                                String title = (t.getTitle() != null && !t.getTitle().trim().isEmpty()) ? t.getTitle().trim() : "Action Plan Task";
                                // De-duplicate on retry
                                if (!existingTitles.contains(title.toLowerCase())) {
                                    CoachActionPlanEntity plan = new CoachActionPlanEntity(
                                            userId,
                                            title,
                                            t.getDescription() != null ? t.getDescription() : "",
                                            t.getEstimatedTimeMinutes() > 0 ? t.getEstimatedTimeMinutes() : 20,
                                            t.getPriority() != null ? t.getPriority() : "MEDIUM",
                                            t.getExpectedOutcome() != null ? t.getExpectedOutcome() : "",
                                            false,
                                            now,
                                            0L,
                                            now
                                    );
                                    coachActionPlanDao.insertActionPlan(plan);
                                    existingTitles.add(title.toLowerCase());
                                }
                            }
                            remoteSuccess = true;
                        }
                    }
                } catch (Exception ignored) {}
            }

            if (!remoteSuccess) {
                // Calibrate offline fallback tasks to Creator DNA
                String gear = (dna != null && dna.getCurrentEquipment() != null && !dna.getCurrentEquipment().isEmpty())
                        ? dna.getCurrentEquipment() : "Smartphone";

                String t1Title = "Draft 3 Hook Variations for Next " + niche + " Video";
                String t2Title = "Calibrate Audio and Lighting with " + gear;
                String t3Title = "Advance Creator Progress in " + niche + " Academy";

                if (!existingTitles.contains(t1Title.toLowerCase())) {
                    coachActionPlanDao.insertActionPlan(new CoachActionPlanEntity(
                            userId, t1Title,
                            ACTION_PLAN_OFFLINE_LABEL + " Write Problem, Curiosity, and Challenge hook variations tailored to " + niche + ".",
                            20, "HIGH", "3 validated hook scripts before shooting.",
                            false, now, 0L, now
                    ));
                    existingTitles.add(t1Title.toLowerCase());
                }

                if (!existingTitles.contains(t2Title.toLowerCase())) {
                    coachActionPlanDao.insertActionPlan(new CoachActionPlanEntity(
                            userId, t2Title,
                            ACTION_PLAN_OFFLINE_LABEL + " Set up your " + gear + ", test audio levels, and verify lighting contrast.",
                            15, "MEDIUM", "Zero audio distortion and balanced eye reflections in footage.",
                            false, now + 86400000L, 0L, now
                    ));
                    existingTitles.add(t2Title.toLowerCase());
                }

                if (!existingTitles.contains(t3Title.toLowerCase())) {
                    coachActionPlanDao.insertActionPlan(new CoachActionPlanEntity(
                            userId, t3Title,
                            ACTION_PLAN_OFFLINE_LABEL + " Complete recommended Academy modules and apply retention practice quiz.",
                            30, "HIGH", "Strengthen foundational mastery and raise Creator Progress Score.",
                            false, now + 172800000L, 0L, now
                    ));
                    existingTitles.add(t3Title.toLowerCase());
                }
            }

            List<CoachActionPlanEntity> updatedPlans = coachActionPlanDao.getActionPlansForUser(userId);
            postCallback(() -> callback.onLoaded(updatedPlans));
        });
    }

    public void createActionPlan(long requestedUserId, String title, String description,
                                 int estimatedMinutes, String priority, String expectedOutcome,
                                 long scheduledDate, ActionPlanCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            String validTitle = (title != null && !title.trim().isEmpty()) ? title.trim() : "Creator Action Task";
            String validPriority = (priority != null && !priority.trim().isEmpty()) ? priority.trim().toUpperCase() : "MEDIUM";
            long now = System.currentTimeMillis();

            CoachActionPlanEntity plan = new CoachActionPlanEntity(
                    userId, validTitle, description != null ? description : "",
                    estimatedMinutes > 0 ? estimatedMinutes : 15,
                    validPriority, expectedOutcome != null ? expectedOutcome : "",
                    false, scheduledDate > 0 ? scheduledDate : now, 0L, now
            );

            long id = coachActionPlanDao.insertActionPlan(plan);
            plan.setId(id);
            postCallback(() -> callback.onSuccess(plan));
        });
    }

    public void toggleActionPlanCompleted(long requestedUserId, long planId, ActionPlanCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            CoachActionPlanEntity plan = coachActionPlanDao.getActionPlanById(planId, userId);
            if (plan == null) {
                postCallback(() -> callback.onError("Action plan not found or unauthorized"));
                return;
            }

            boolean newStatus = !plan.isCompleted();
            long completedAt = newStatus ? System.currentTimeMillis() : 0L;
            coachActionPlanDao.updateActionPlanStatus(planId, userId, newStatus, completedAt);
            plan.setCompleted(newStatus);
            plan.setCompletedAt(completedAt);

            postCallback(() -> callback.onSuccess(plan));
        });
    }

    public void rescheduleActionPlan(long requestedUserId, long planId, long newDate, SimpleCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            int updated = coachActionPlanDao.rescheduleActionPlan(planId, userId, newDate);
            if (updated > 0) {
                postCallback(callback::onSuccess);
            } else {
                postCallback(() -> callback.onError("Action plan not found or unauthorized"));
            }
        });
    }

    public void deleteActionPlan(long requestedUserId, long planId, SimpleCallback callback) {
        executor.execute(() -> {
            long userId = resolveAuthenticatedUserId(requestedUserId);
            if (userId <= 0) {
                postCallback(() -> callback.onError("Unauthenticated user session"));
                return;
            }

            int deleted = coachActionPlanDao.deleteActionPlan(planId, userId);
            if (deleted > 0) {
                postCallback(callback::onSuccess);
            } else {
                postCallback(() -> callback.onError("Action plan not found or unauthorized"));
            }
        });
    }

    private void seedDefaultActionPlans(long userId) {
        CreatorDnaEntity dna = creatorDnaDao != null ? creatorDnaDao.getDnaByUserId(userId) : null;
        String niche = (dna != null && dna.getSelectedDomains() != null) ? dna.getSelectedDomains() : "Tech & Coding";
        long now = System.currentTimeMillis();

        CoachActionPlanEntity task1 = new CoachActionPlanEntity(
                userId, "Write 3 Hook Variations for Next " + niche + " Video",
                "Draft Problem, Curiosity, and Challenge hook variations before shooting.",
                20, "HIGH", "3 validated hook options with strong first-sentence curiosity.",
                false, now, 0L, now
        );
        CoachActionPlanEntity task2 = new CoachActionPlanEntity(
                userId, "Audit Audio and Lighting Setup",
                "Clean camera lens, test lavalier microphone distance, face window for key light.",
                15, "MEDIUM", "Zero audio clipping and clear eye catchlights in sample test footage.",
                false, now + 86400000L, 0L, now
        );
        CoachActionPlanEntity task3 = new CoachActionPlanEntity(
                userId, "Complete Academy Content Scripting & Retention Module",
                "Watch lesson modules and complete retention practice quiz.",
                30, "HIGH", "Master the retention-drop formula and boost creator score.",
                false, now + 172800000L, 0L, now
        );

        coachActionPlanDao.insertActionPlan(task1);
        coachActionPlanDao.insertActionPlan(task2);
        coachActionPlanDao.insertActionPlan(task3);
    }
}
