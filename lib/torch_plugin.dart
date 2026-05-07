import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class TorchPlugin {
  static const _channel = MethodChannel('torch_plugin');

  static Future<void> onLight(BuildContext context) => _invoke('onLight', context);

  static Future<void> offLight(BuildContext context) => _invoke('offLight', context);

  static Future<void> toggleLight(BuildContext context) => _invoke('toggleLight', context);

  static Future<void> _invoke(String method, BuildContext context) async {
    if (!Platform.isAndroid) {
      _showUnsupportedDialog(context);
      return;
    }
    await _channel.invokeMethod<void>(method);
  }

  static void _showUnsupportedDialog(BuildContext context) {
    showDialog<void>(
      context: context,
      builder: (c) => AlertDialog(
        title: const Text('Not Supported'),
        content: const Text('Flashlight control is not supported on this platform.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(c),
            child: const Text('OK'),
          ),
        ],
      ),
    );
  }
}
