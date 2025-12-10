name: Bug report
about: Create a report to help us improve
labels: bug
assignees: ''

title: '[Bug] '
body:
  - type: markdown
    attributes:
      value: |
        Thanks for taking the time to file a bug!
  - type: input
    id: summary
    attributes:
      label: Summary
      description: A clear and concise description of the bug
      placeholder: The app crashes when...
    validations:
      required: true
  - type: textarea
    id: steps
    attributes:
      label: Steps to reproduce
      description: How do we reproduce the behavior?
      placeholder: 1) Open app 2) Tap ... 3) Observe ...
    validations:
      required: true
  - type: textarea
    id: expected
    attributes:
      label: Expected behavior
    validations:
      required: true
  - type: textarea
    id: actual
    attributes:
      label: Actual behavior / Screenshots
  - type: input
    id: device
    attributes:
      label: Device and OS
      placeholder: Pixel 7 - Android 14
  - type: input
    id: version
    attributes:
      label: App version / commit
      placeholder: v1.0 / abc123
  - type: textarea
    id: logs
    attributes:
      label: Logs
      description: Paste relevant logs (adb logcat)
      render: shell
