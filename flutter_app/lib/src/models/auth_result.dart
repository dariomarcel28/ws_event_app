import 'user.dart';

class AuthResult {
  const AuthResult({required this.token, required this.user});

  final String token;
  final User user;

  AuthResult copyWith({String? token, User? user}) {
    return AuthResult(
      token: token ?? this.token,
      user: user ?? this.user,
    );
  }
}
