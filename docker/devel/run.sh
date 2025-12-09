docker run -d \
  --gpus all \
  --ipc=host \
  --ulimit memlock=-1 \
  --ulimit stack=67108864 \
  -p 2922:22 \
  -v $SSH_AUTH_SOCK:/ssh-agent \
  -e SSH_AUTH_SOCK:=/ssh-agent \
  -v ~/.gitconfig:/home/developer/.gitconfig \
  -v .:/code/akka-llama-lab \
  -v ../trtllm_data:/data \
  -v ~/.gradle:/home/developer/.gradle \
  --name akka-llama-lab \
  ghcr.io/tringh/java-trtllm-devel:latest
