import 'dart:convert';

import '../models/auth_result.dart';
import '../models/user.dart';
import 'api_client.dart';
import 'token_storage.dart';

class AuthService {
  AuthService(this._client, this._tokenStorage);

  final ApiClient _client;
  final TokenStorage _tokenStorage;

  Future<AuthResult> login({required String username, required String password}) async {
    final response = await _client.post(
      '/auth/login',
      body: jsonEncode(<String, dynamic>{
        'username': username,
        'password': password,
      }),
    );

    final Map<String, dynamic> body = _client.decodeBody(response);
    if (response.statusCode != 200 || body['success'] != true) {
      final message = body['message'] as String? ?? 'Credenciales inválidas';
      throw Exception(message);
    }

    final data = body['data'] as Map<String, dynamic>;
    final token = data['token'] as String;
    final userMap = data['user'] as Map<String, dynamic>;
    final user = User.fromJson(userMap);
    final result = AuthResult(token: token, user: user);
    await _tokenStorage.saveSession(token: token, user: userMap);
    return result;
  }

  Future<AuthResult?> restoreSession() async {
    final stored = await _tokenStorage.readSession();
    if (stored == null) {
      return null;
    }
    final (token, userMap) = stored;
    if (userMap == null) {
      return AuthResult(
        token: token,
        user: const User(
          id: 0,
          username: 'Desconocido',
          fullName: 'Usuario',
        ),
      );
    }
    return AuthResult(
      token: token,
      user: User.fromJson(userMap),
    );
  }
}
