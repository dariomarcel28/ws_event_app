import 'package:flutter/material.dart';

ThemeData buildThemeData() {
  final colorScheme = ColorScheme.fromSeed(seedColor: const Color(0xFF0051A2));
  return ThemeData(
    colorScheme: colorScheme,
    useMaterial3: true,
    scaffoldBackgroundColor: Colors.grey.shade50,
    inputDecorationTheme: const InputDecorationTheme(
      border: OutlineInputBorder(),
    ),
    appBarTheme: AppBarTheme(
      backgroundColor: colorScheme.primary,
      foregroundColor: colorScheme.onPrimary,
      elevation: 0,
    ),
  );
}
