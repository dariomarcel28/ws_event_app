class User {
  const User({
    required this.id,
    required this.username,
    required this.fullName,
    this.role,
    this.email,
    this.photoUrl,
    this.phone,
  });

  final int id;
  final String username;
  final String fullName;
  final int? role;
  final String? email;
  final String? photoUrl;
  final String? phone;

  factory User.fromJson(Map<String, dynamic> json) {
    return User(
      id: (json['id'] as num).toInt(),
      username: json['username'] as String,
      fullName: json['fullName'] as String? ?? json['full_name'] as String? ?? '',
      role: (json['rol'] as num?)?.toInt(),
      email: json['email'] as String?,
      photoUrl: json['foto'] as String?,
      phone: json['phone'] as String?,
    );
  }
}
