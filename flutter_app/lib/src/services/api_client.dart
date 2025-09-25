import 'dart:convert';

import 'package:http/http.dart' as http;

class ApiClient {
  ApiClient({
    http.Client? httpClient,
    String? baseUrl,
  })  : _httpClient = httpClient ?? http.Client(),
        _baseUrl = baseUrl ?? const String.fromEnvironment('API_BASE_URL', defaultValue: 'http://localhost:8080');

  final http.Client _httpClient;
  final String _baseUrl;

  Uri _resolve(String path, [Map<String, dynamic>? queryParameters]) {
    final sanitized = path.startsWith('/') ? path : '/$path';
    return Uri.parse(_baseUrl + sanitized).replace(queryParameters: queryParameters);
  }

  Future<http.Response> post(
    String path, {
    Map<String, String>? headers,
    Object? body,
  }) {
    return _httpClient.post(
      _resolve(path),
      headers: {
        'Content-Type': 'application/json',
        if (headers != null) ...headers,
      },
      body: body,
    );
  }

  Future<http.Response> get(
    String path, {
    Map<String, String>? headers,
    Map<String, dynamic>? queryParameters,
  }) {
    return _httpClient.get(
      _resolve(path, queryParameters),
      headers: headers,
    );
  }

  Map<String, dynamic> decodeBody(http.Response response) {
    if (response.body.isEmpty) {
      return <String, dynamic>{};
    }
    return jsonDecode(utf8.decode(response.bodyBytes)) as Map<String, dynamic>;
  }
}
