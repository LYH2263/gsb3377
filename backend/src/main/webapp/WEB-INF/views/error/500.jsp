<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>500 - 服务器错误</title>
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; background: #f0f2f5; display: flex; align-items: center; justify-content: center; min-height: 100vh; }
        .error-container { text-align: center; padding: 40px; }
        .error-code { font-size: 120px; font-weight: 700; color: #ea4335; line-height: 1; }
        .error-msg { font-size: 24px; color: #5f6368; margin: 16px 0 32px; }
        .back-btn { display: inline-block; padding: 12px 32px; background: #1a73e8; color: #fff; border-radius: 8px; text-decoration: none; font-size: 16px; transition: background 0.2s; }
        .back-btn:hover { background: #1557b0; }
    </style>
</head>
<body>
    <div class="error-container">
        <div class="error-code">500</div>
        <div class="error-msg">服务器内部错误，请稍后重试</div>
        <a href="<%=request.getContextPath()%>/dashboard" class="back-btn">返回首页</a>
    </div>
</body>
</html>
