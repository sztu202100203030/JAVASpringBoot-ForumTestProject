package com.example.forumtest.config;

import com.example.forumtest.pojo.Comment;
import com.example.forumtest.pojo.Forum;
import com.example.forumtest.pojo.Post;
import com.example.forumtest.pojo.Role;
import com.example.forumtest.pojo.User;
import com.example.forumtest.repository.CommentRepository;
import com.example.forumtest.repository.ForumRepository;
import com.example.forumtest.repository.PostRepository;
import com.example.forumtest.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * @author 蔡坤龙
 * @version 1.0
 */

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ForumRepository forumRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PostRepository postRepository;

    private final Random random = new Random();
    @Override
    public void run(String... args) throws Exception {
        createTestUser();
        createForumCategories();
        createTestPosts();
        createTestComments();
    }
    public void createTestUser() {
        // 创建测试普通用户
        if (userRepository.findByEmail("user@example.com") == null) {
            User testUser = new User();
            testUser.setUserName("testuser");
            testUser.setPassword(passwordEncoder.encode("123456"));
            testUser.setEmail("user@example.com");
            testUser.setRole(Role.USER);
            userRepository.save(testUser);
            System.out.println("创建测试普通用户: user@example.com / 123456");
        }

        // 创建测试管理员用户
        if (userRepository.findByEmail("admin@example.com") == null) {
            User adminUser = new User();
            adminUser.setUserName("admin");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            adminUser.setEmail("admin@example.com");
            adminUser.setRole(Role.ADMIN);
            userRepository.save(adminUser);
            System.out.println("创建测试管理员: admin@example.com / admin123");
        }

        // 创建更多测试用户
        List<String[]> testUsers = Arrays.asList(
                new String[]{"john_doe", "john@example.com", "password123", "USER"},
                new String[]{"jane_smith", "jane@example.com", "password123", "USER"},
                new String[]{"alice_wonder", "alice@example.com", "password123", "USER"},
                new String[]{"bob_builder", "bob@example.com", "password123", "USER"},
                new String[]{"charlie_tech", "charlie@example.com", "password123", "USER"},
                new String[]{"david_coder", "david@example.com", "password123", "USER"}
        );

        for (String[] userData : testUsers) {
            if (userRepository.findByEmail(userData[1]) == null) {
                User user = new User();
                user.setUserName(userData[0]);
                user.setEmail(userData[1]);
                user.setPassword(passwordEncoder.encode(userData[2]));
                user.setRole(Role.valueOf(userData[3]));
                userRepository.save(user);
                System.out.println("创建测试用户: " + userData[1] + " / " + userData[2]);
            }
        }
    }
    private void createForumCategories() {
        // 检查是否已有数据
        if (forumRepository.count() > 0) {
            System.out.println("论坛板块数据已存在，跳过初始化");
            return;
        }

        System.out.println("开始初始化论坛板块...");

        // 1. 创建顶级分类
        Forum mainCategory = createForum("主分类区", "论坛的主要分类区域", 1, null);
        Forum techCategory = createForum("技术交流", "各种技术讨论和学习交流", 2, null);
        Forum lifeCategory = createForum("生活休闲", "生活、娱乐、休闲话题", 3, null);
        Forum marketCategory = createForum("交易市场", "二手交易、求购信息", 4, null);

        // 2. 为主分类区创建子版块
        Forum announcement = createForum("公告区", "论坛公告和重要通知", 1, mainCategory);
        Forum suggestion = createForum("建议反馈", "对论坛的建议和问题反馈", 2, mainCategory);
        Forum newbieGuide = createForum("新手入门", "新用户引导和帮助", 3, mainCategory);

        // 3. 为技术交流创建子版块
        Forum javaForum = createForum("Java开发", "Java语言、Spring框架相关讨论", 1, techCategory);
        Forum pythonForum = createForum("Python开发", "Python编程、Django/Flask框架", 2, techCategory);
        Forum frontendForum = createForum("前端技术", "HTML/CSS/JavaScript/React/Vue", 3, techCategory);
        Forum backendForum = createForum("后端架构", "服务器、数据库、微服务架构", 4, techCategory);
        Forum mobileForum = createForum("移动开发", "Android/iOS/React Native开发", 5, techCategory);
        Forum aiForum = createForum("人工智能", "机器学习、深度学习、AI应用", 6, techCategory);

        // 4. 为生活休闲创建子版块
        Forum chatForum = createForum("闲聊灌水", "轻松话题，随意聊天", 1, lifeCategory);
        Forum gameForum = createForum("游戏天地", "游戏攻略、心得交流", 2, lifeCategory);
        Forum movieForum = createForum("影视音乐", "电影、电视剧、音乐推荐", 3, lifeCategory);
        Forum sportsForum = createForum("体育健身", "体育赛事、健身锻炼", 4, lifeCategory);
        Forum travelForum = createForum("旅行摄影", "旅行攻略、摄影技巧", 5, lifeCategory);

        // 5. 为交易市场创建子版块
        Forum buyForum = createForum("求购专区", "发布求购信息", 1, marketCategory);
        Forum sellForum = createForum("出售专区", "发布出售信息", 2, marketCategory);
        Forum serviceForum = createForum("服务专区", "技能服务、兼职招聘", 3, marketCategory);

        System.out.println("论坛板块初始化完成，共创建 " + forumRepository.count() + " 个版块");
    }

    private Forum createForum(String name, String description, int order, Forum parent) {
        Forum forum = new Forum();
        forum.setName(name);
        forum.setDescription(description);
        forum.setDisplayOrder(order);

        if (parent != null) {
            forum.setParentForum(parent);
            parent.addSubForum(forum);
        }

        return forumRepository.save(forum);
    }

    private void createTestPosts() {
        // 检查是否已有帖子数据
        if (postRepository.count() > 0) {
            System.out.println("帖子数据已存在，跳过初始化");
            return;
        }

        System.out.println("开始创建测试帖子...");

        // 获取用户和版块
        User admin = userRepository.findByEmail("admin@example.com");
        User testUser = userRepository.findByEmail("user@example.com");
        User john = userRepository.findByEmail("john@example.com");
        User jane = userRepository.findByEmail("jane@example.com");

        // 获取一些版块
        List<Forum> forums = forumRepository.findAll();
        if (forums.isEmpty()) {
            System.out.println("没有可用的版块，无法创建帖子");
            return;
        }

        Forum javaForum = findForumByName(forums, "Java开发");
        Forum pythonForum = findForumByName(forums, "Python开发");
        Forum frontendForum = findForumByName(forums, "前端技术");
        Forum announcementForum = findForumByName(forums, "公告区");
        Forum chatForum = findForumByName(forums, "闲聊灌水");

        // 1. 创建公告帖（置顶）
        createPost("欢迎来到论坛测试版！",
                "欢迎各位用户来到我们的论坛测试版。在这里，你可以讨论技术、分享生活、交流心得。如有任何问题或建议，请在建议反馈版块提出。",
                admin, announcementForum, true, false, 150);

        // 2. 创建Java相关帖子
        createPost("Spring Boot入门指南",
                "Spring Boot 是创建独立运行的、生产级别的Spring应用程序的框架。它内置了Tomcat、Jetty或Undertow服务器，让你可以快速构建应用。\n\n主要特性包括：\n1. 创建独立的Spring应用程序\n2. 直接嵌入Tomcat、Jetty或Undertow\n3. 提供starter依赖简化配置\n4. 自动配置Spring和第三方库\n5. 提供生产就绪的特性",
                admin, javaForum, false, false, 89);

        createPost("Java 21新特性讨论",
                "Java 21带来了许多令人兴奋的新特性，包括虚拟线程的正式发布、分代ZGC、记录模式的增强等。大家对这些新特性有什么看法？在实际项目中是否有应用？",
                john, javaForum, false, false, 45);

        createPost("求推荐Java学习路线",
                "大家好，我是Java初学者，目前已经学习了Java基础语法，想请教各位大佬，接下来的学习路线应该是怎样的？应该先学Spring还是先深入研究多线程和JVM？",
                testUser, javaForum, false, false, 23);

        // 3. 创建Python相关帖子
        createPost("Python异步编程入门",
                "Python的asyncio库为异步编程提供了强大的支持。本文将介绍async/await的基本用法，以及如何在项目中正确使用异步编程提高性能。",
                jane, pythonForum, false, false, 67);

        createPost("Django vs Flask如何选择？",
                "在开始新的Python Web项目时，经常面临选择Django还是Flask的困境。Django功能全面但较重，Flask灵活但需要自己集成很多功能。大家在实际项目中是如何选择的？",
                john, pythonForum, true, false, 34);

        // 4. 创建前端相关帖子
        createPost("React 18新特性深度解析",
                "React 18带来了并发渲染、自动批处理、Suspense等重大更新。这些新特性如何改变我们的开发方式？在实际项目中应该如何应用？",
                admin, frontendForum, true, false, 102);

        createPost("Vue 3 Composition API使用心得",
                "使用Vue 3的Composition API一段时间了，相比Options API确实更加灵活，代码组织也更清晰。不过学习曲线稍陡，大家有什么使用技巧可以分享吗？",
                jane, frontendForum, false, false, 56);

        createPost("前端性能优化实践",
                "分享一些在前端项目中的性能优化经验：\n1. 代码分割和懒加载\n2. 图片优化策略\n3. 减少重绘和回流\n4. 使用Web Workers处理耗时任务\n5. 服务端渲染的应用场景",
                admin, frontendForum, false, false, 78);

        // 5. 创建闲聊灌水帖子
        createPost("周末大家都去哪里玩？",
                "这周末天气不错，大家有什么好去处推荐吗？最近发现了一个不错的露营地点，有山有水，环境清幽。",
                testUser, chatForum, false, false, 12);

        createPost("最近有什么好看的电影推荐？",
                "院线电影和流媒体平台都可以，类型不限，只要剧情精彩就行！最近看了《奥本海默》，诺兰的电影还是一如既往的高水准。",
                john, chatForum, false, false, 19);

        createPost("健身打卡贴，坚持就是胜利！",
                "开个健身打卡贴，大家一起监督。今天完成了：\n- 跑步5公里\n- 深蹲3组\n- 卧推3组\n\n目标：坚持30天，减重5kg！",
                jane, chatForum, false, false, 8);

        // 6. 创建更多技术讨论帖
        createPost("微服务架构设计经验分享",
                "在设计和实施微服务架构时，我们遇到了服务拆分、数据一致性、服务发现等问题。分享一下我们的解决方案和经验教训。",
                admin, findForumByName(forums, "后端架构"), false, false, 45);

        createPost("机器学习实战项目分享",
                "最近完成了一个基于TensorFlow的图像分类项目，准确率达到了95%。分享一下数据集处理、模型选择和训练优化的经验。",
                jane, findForumByName(forums, "人工智能"), false, false, 31);

        createPost("移动端性能优化技巧",
                "在开发React Native应用时，遇到了一些性能瓶颈。分享一下我们在列表渲染、图片加载、内存管理等方面的优化经验。",
                john, findForumByName(forums, "移动开发"), false, false, 27);

        System.out.println("测试帖子创建完成，共创建 " + postRepository.count() + " 个帖子");
    }

    private void createPost(String title, String content, User author, Forum forum,
                            boolean isSticky, boolean isLocked, int viewCount) {
        Post post = new Post();
        post.setTitle(title);
        post.setContent(content);
        post.setAuthor(author);
        post.setForum(forum);
        post.setIsSticky(isSticky);
        post.setIsLocked(isLocked);
        post.setViewCount(viewCount);
        post.setCreatedAt(LocalDateTime.now().minusDays((int)(Math.random() * 30)));

        postRepository.save(post);
        System.out.println("创建帖子: " + title + " (作者: " + author.getUserName() + ", 版块: " + forum.getName() + ")");
    }
    private void createTestComments() {
        // 检查是否已有评论数据
        if (commentRepository.count() > 0) {
            System.out.println("评论数据已存在，跳过初始化");
            return;
        }

        System.out.println("开始创建测试评论...");

        // 获取所有用户
        List<User> users = userRepository.findAll();
        if (users.size() < 3) {
            System.out.println("用户数量不足，无法创建评论");
            return;
        }

        // 获取所有帖子
        List<Post> posts = postRepository.findAll();
        if (posts.isEmpty()) {
            System.out.println("没有可用的帖子，无法创建评论");
            return;
        }

        // 为每个帖子创建一些评论和回复
        for (Post post : posts) {
            int commentCount = 3 + random.nextInt(7); // 每个帖子3-9条评论

            // 存储一级评论，用于后续回复
            List<Comment> topLevelComments = new java.util.ArrayList<>();

            for (int i = 0; i < commentCount; i++) {
                User author = users.get(random.nextInt(users.size()));

                Comment comment = new Comment();
                comment.setPost(post);
                comment.setAuthor(author);
                comment.setContent(getRandomCommentContent(post.getTitle()));
                comment.setParent(null); // 一级评论
                comment.setCreatedAt(LocalDateTime.now().minusDays(random.nextInt(7)));

                commentRepository.save(comment);
                topLevelComments.add(comment);

                System.out.println("创建评论: 帖子《" + post.getTitle() + "》 - " +
                        comment.getContent().substring(0, Math.min(20, comment.getContent().length())) + "...");

                // 30%的概率为这条评论创建回复
                if (random.nextDouble() < 0.3 && topLevelComments.size() > 1) {
                    createRepliesForComment(comment, users, post);
                }
            }

            // 为一些一级评论创建回复
            for (Comment topComment : topLevelComments) {
                if (random.nextDouble() < 0.4) { // 40%的概率创建回复链
                    createReplyChain(topComment, users, post, 1 + random.nextInt(3)); // 1-3层回复链
                }
            }
        }

        System.out.println("测试评论创建完成，共创建 " + commentRepository.count() + " 条评论");
    }

    private void createRepliesForComment(Comment parentComment, List<User> users, Post post) {
        int replyCount = 1 + random.nextInt(3); // 1-3条回复

        for (int i = 0; i < replyCount; i++) {
            User replyAuthor = users.get(random.nextInt(users.size()));

            // 确保回复者不是原评论作者
            while (replyAuthor.getUserId()==parentComment.getAuthor().getUserId()) {
                replyAuthor = users.get(random.nextInt(users.size()));
            }

            Comment reply = new Comment();
            reply.setPost(post);
            reply.setAuthor(replyAuthor);
            reply.setContent(getRandomReplyContent(parentComment.getAuthor().getUserName()));
            // 两层+@：父统一挂在根评论
            reply.setParent(parentComment);
            // 回复根评论，不设置 @ 对象
            reply.setReplyToUser(null);
            reply.setCreatedAt(parentComment.getCreatedAt().plusHours(1 + random.nextInt(24)));

            commentRepository.save(reply);

            System.out.println("  创建回复: @" + parentComment.getAuthor().getUserName() + " - " +
                    reply.getContent().substring(0, Math.min(20, reply.getContent().length())) + "...");
        }
    }

    private void createReplyChain(Comment startComment, List<User> users, Post post, int depth) {
        if (depth <= 0) return;

        Comment currentComment = startComment;
        for (int i = 0; i < depth; i++) {
            User replyAuthor = users.get(random.nextInt(users.size()));

            // 确保回复者不是被回复评论的作者
            while (replyAuthor.getUserId()==currentComment.getAuthor().getUserId()) {
                replyAuthor = users.get(random.nextInt(users.size()));
            }

            Comment reply = new Comment();
            reply.setPost(post);
            reply.setAuthor(replyAuthor);
            reply.setContent(getChainReplyContent(currentComment.getAuthor().getUserName(), i + 1));
            // 两层+@：所有回复的 parent 都指向根评论 startComment
            reply.setParent(startComment);
            // @ 被回复者：仅当回复对象不是根评论时才设置
            if (currentComment != startComment) {
                reply.setReplyToUser(currentComment.getAuthor());
            } else {
                reply.setReplyToUser(null);
            }
            reply.setCreatedAt(currentComment.getCreatedAt().plusHours(1 + random.nextInt(12)));

            commentRepository.save(reply);

            System.out.println("  创建回复链" + (i + 1) + ": @" + currentComment.getAuthor().getUserName() + " - " +
                    reply.getContent().substring(0, Math.min(20, reply.getContent().length())) + "...");

            currentComment = reply;
        }
    }

    private String getRandomCommentContent(String postTitle) {
        String[] responses = {
                "这篇文章写得太好了！感谢分享！",
                "学到了很多新知识，受益匪浅。",
                "有一个问题想请教：",
                "楼主的分析很到位，我也有类似的经历。",
                "这个技术点我之前也遇到过，分享下我的经验...",
                "赞！期待楼主的下一篇分享。",
                "有没有相关的代码示例可以参考？",
                "这个方案在实际项目中效果如何？",
                "感谢楼主的总结，对我帮助很大。",
                "我最近也在研究这个方向，可以交流一下。",
                "楼主的观点很新颖，给了我新的启发。",
                "这个教程对新手非常友好，点赞！",
                "有没有推荐的进阶学习资料？",
                "在实际应用中需要注意哪些问题？",
                "这个技术现在的发展趋势怎么样？",
                "楼主的实践经验很宝贵，谢谢分享。",
                "我按照教程试了一下，效果不错！",
                "有没有考虑过与其他技术结合使用？",
                "这个方案的性能表现如何？",
                "期待楼主分享更多实战经验。"
        };

        // 根据帖子标题定制一些回复
        if (postTitle.contains("Spring")) {
            return "Spring Boot的自动配置确实很方便，我在项目中也经常用到。";
        } else if (postTitle.contains("Python")) {
            return "Python的asyncio确实强大，但调试起来有点麻烦。";
        } else if (postTitle.contains("React")) {
            return "React 18的并发渲染确实提升了用户体验！";
        } else if (postTitle.contains("Vue")) {
            return "Composition API确实比Options API更灵活！";
        } else if (postTitle.contains("电影")) {
            return "最近《流浪地球2》也很不错，特效很棒！";
        } else if (postTitle.contains("健身")) {
            return "加油！我也在健身，一起坚持！";
        }

        return responses[random.nextInt(responses.length)];
    }

    private String getRandomReplyContent(String repliedToUsername) {
        // 展示层通过 replyToUser 来决定 "@谁"，这里生成纯内容
        String[] replies = {
                "说得很对，我完全同意！",
                "这个补充很有帮助，感谢分享！",
                "这个观点我有点不同看法，可以讨论一下。",
                "你提到的这个点很重要！",
                "实践经验很宝贵，受教了！",
                "同意这个说法，补充一点我的看法。",
                "这个情况我也遇到过，确实如此。",
                "这个建议不错，值得尝试。",
                "这个回复解决了我的疑问！",
                "这个细节很关键，赞。"
        };

        return replies[random.nextInt(replies.length)];
    }

    private String getChainReplyContent(String repliedToUsername, int depth) {
        // 展示层通过 replyToUser 来决定 "@谁"，这里生成纯内容
        if (depth == 1) {
            return "这个观点我很认同！";
        } else if (depth == 2) {
            return "确实，说得很有道理。";
        } else {
            return "我也同意这个看法。";
        }
    }

    private Forum findForumByName(List<Forum> forums, String name) {
        return forums.stream()
                .filter(f -> f.getName().equals(name))
                .findFirst()
                .orElse(forums.get(0)); // 如果找不到，返回第一个版块
    }
}